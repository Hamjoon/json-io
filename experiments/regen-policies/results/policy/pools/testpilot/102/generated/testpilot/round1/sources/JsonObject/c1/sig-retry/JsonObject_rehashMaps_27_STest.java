package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@code JsonObject#rehashMaps()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The method does not remove or corrupt existing entries.</li>
 *   <li>Nested {@code JsonObject} instances are also processed.</li>
 *   <li>The internal map implementation after rehashing is a concrete {@code Map}
 *       (typically {@code HashMap} or {@code LinkedHashMap}).</li>
 * </ul>
 */
public class JsonObject_rehashMaps_27_STest {

    /**
     * Finds the private field inside {@link JsonObject} that holds the underlying map.
     * The exact name of the field may differ between library versions, so we locate it
     * by type rather than by name.
     *
     * @return the {@link Field} representing the internal map
     */
    private static Field findInternalMapField() {
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new IllegalStateException("Unable to locate the internal Map field in JsonObject");
    }

    @Test
    public void testRehashMaps() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a JsonObject with a nested JsonObject
        // ------------------------------------------------------------
        JsonObject outer = new JsonObject();
        outer.put("key1", "value1");

        JsonObject inner = new JsonObject();
        inner.put("innerKey", 42);
        outer.put("inner", inner);

        // ------------------------------------------------------------
        // Use reflection to obtain the private map field of JsonObject
        // ------------------------------------------------------------
        Field mapField = findInternalMapField();

        @SuppressWarnings("unchecked")
        Map<String, Object> outerMapBefore = (Map<String, Object>) mapField.get(outer);
        @SuppressWarnings("unchecked")
        Map<String, Object> innerMapBefore = (Map<String, Object>) mapField.get(inner);

        // sanity checks before rehash
        assertEquals(2, outerMapBefore.size());
        assertEquals(1, innerMapBefore.size());

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        outer.rehashMaps();

        // ------------------------------------------------------------
        // Assert – verify that the structure and contents are intact
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, Object> outerMapAfter = (Map<String, Object>) mapField.get(outer);
        @SuppressWarnings("unchecked")
        Map<String, Object> innerMapAfter = (Map<String, Object>) mapField.get(inner);

        // maps must still contain the same number of entries
        assertEquals(2, outerMapAfter.size());
        assertEquals("value1", outerMapAfter.get("key1"));
        assertTrue(outerMapAfter.get("inner") instanceof JsonObject);

        assertEquals(1, innerMapAfter.size());
        assertEquals(42, innerMapAfter.get("innerKey"));

        // The concrete implementation after rehash is expected to be a concrete Map.
        // Json‑io typically switches to a HashMap, but we accept either HashMap or LinkedHashMap.
        assertThat(outerMapAfter.getClass().getName(),
                Matchers.anyOf(
                        Matchers.equalTo(java.util.HashMap.class.getName()),
                        Matchers.equalTo(java.util.LinkedHashMap.class.getName())
                ));

        assertThat(innerMapAfter.getClass().getName(),
                Matchers.anyOf(
                        Matchers.equalTo(java.util.HashMap.class.getName()),
                        Matchers.equalTo(java.util.LinkedHashMap.class.getName())
                ));
    }
}
