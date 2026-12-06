package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@code rehashMaps()} method of {@link JsonObject}.
 * The test verifies that:
 * <ul>
 *   <li>All key/value pairs from the internal {@code keys}/{@code items} arrays are
 *       transferred to {@code jsonStore} and the {@code target} map.</li>
 *   <li>The {@code keys} and {@code items} arrays are cleared (set to {@code null}).</li>
 *   <li>The cached {@code hash} field is invalidated (set to {@code null}).</li>
 * </ul>
 */
public class JsonObject_rehashMaps_27_SBDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a JsonObject and inject the internal state via reflection
        // --------------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();

        // keys and items arrays
        Object[] keys = new Object[] { "first", "second" };
        Object[] items = new Object[] { 10, 20 };

        // internal jsonStore map
        Map<Object, Object> jsonStore = new HashMap<>();

        // target map (the map that JsonObject is wrapping)
        Map<Object, Object> targetMap = new HashMap<>();

        // a dummy hash value to ensure it gets cleared
        Integer dummyHash = 999;

        // Helper to set a private field
        setField(jsonObject, "keys", keys);
        setField(jsonObject, "items", items);
        setField(jsonObject, "jsonStore", jsonStore);
        setField(jsonObject, "target", targetMap);
        setField(jsonObject, "hash", dummyHash);

        // --------------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------------
        jsonObject.rehashMaps();

        // --------------------------------------------------------------------
        // Assert – verify the expected side‑effects
        // --------------------------------------------------------------------
        // 1. jsonStore now contains the transferred entries
        assertEquals(2, jsonStore.size());
        assertEquals(10, jsonStore.get("first"));
        assertEquals(20, jsonStore.get("second"));

        // 2. target map also contains the same entries
        assertEquals(2, targetMap.size());
        assertEquals(10, targetMap.get("first"));
        assertEquals(20, targetMap.get("second"));

        // 3. keys and items arrays have been cleared (null)
        assertNull(getField(jsonObject, "keys"));
        assertNull(getField(jsonObject, "items"));

        // 4. hash field has been invalidated (null)
        assertNull(getField(jsonObject, "hash"));
    }

    // ------------------------------------------------------------------------
    // Reflection utilities
    // ------------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
