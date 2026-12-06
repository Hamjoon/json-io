package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.util.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonWriter#ensureJsonPrimitiveKeys(Map)}.
 */
public class JsonWriter_ensureJsonPrimitiveKeys_14_STest {

    /**
     * Verifies that {@code ensureJsonPrimitiveKeys} converts non‑primitive map keys to
     * their {@code toString()} representation, returns {@code true} when a conversion
     * occurs, and leaves a map with only primitive keys untouched (returning {@code false}).
     */
    @Test
    public void testEnsureJsonPrimitiveKeys() {
        // --------------------------------------------------------------------
        // 1. Map with a non‑primitive key – conversion should happen.
        // --------------------------------------------------------------------
        class CustomKey {
            @Override
            public String toString() {
                return "customKey";
            }
        }

        // JsonObject (a subclass of LinkedHashMap used by json‑io) is required
        // because JsonWriter only rewrites maps that are instances of JsonObject.
        Map<Object, Object> mapWithObjectKey = new JsonObject();
        CustomKey ck = new CustomKey();
        mapWithObjectKey.put(ck, "value1");

        // Call the method under test.
        boolean changed = JsonWriter.ensureJsonPrimitiveKeys(mapWithObjectKey);

        // The method should report that a change was made.
        assertTrue("Method should return true when a non‑primitive key is converted", changed);
        // The original key object must no longer be present.
        assertFalse("Original non‑primitive key should be removed", mapWithObjectKey.containsKey(ck));
        // The map must now contain a String key equal to the object's toString().
        assertTrue("Map should now contain the string representation of the original key",
                mapWithObjectKey.containsKey("customKey"));
        // The value must be preserved.
        assertEquals("value1", mapWithObjectKey.get("customKey"));
        // Size should still be 1.
        assertEquals(1, mapWithObjectKey.size());

        // --------------------------------------------------------------------
        // 2. Map that already uses JSON‑primitive keys – no conversion.
        // --------------------------------------------------------------------
        Map<Object, Object> mapWithPrimitiveKeys = new JsonObject();
        mapWithPrimitiveKeys.put("stringKey", 123);
        mapWithPrimitiveKeys.put(456, true);
        mapWithPrimitiveKeys.put(Boolean.TRUE, "boolKey");

        // Call the method again.
        boolean unchanged = JsonWriter.ensureJsonPrimitiveKeys(mapWithPrimitiveKeys);

        // No conversion should have been performed.
        assertFalse("Method should return false when no conversion is needed", unchanged);
        // The map must remain exactly as it was.
        assertEquals(3, mapWithPrimitiveKeys.size());
        assertEquals(123, mapWithPrimitiveKeys.get("stringKey"));
        assertEquals(true, mapWithPrimitiveKeys.get(456));
        assertEquals("boolKey", mapWithPrimitiveKeys.get(Boolean.TRUE));
    }
}
