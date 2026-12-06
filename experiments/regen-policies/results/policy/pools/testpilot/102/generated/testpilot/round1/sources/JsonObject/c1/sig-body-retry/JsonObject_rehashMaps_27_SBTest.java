package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code rehashMaps()} method of {@link JsonObject}.
 * The test verifies that:
 * <ul>
 *   <li>All key/value pairs from the internal {@code keys}/{@code items} arrays are transferred
 *       to the {@code jsonStore} map.</li>
 *   <li>If the {@code target} field is a {@link Map}, the same entries are also added to it.</li>
 *   <li>The {@code keys} and {@code items} arrays are cleared (set to {@code null}).</li>
 *   <li>The cached {@code hash} value is invalidated (reset to {@code 0}).</li>
 * </ul>
 */
public class JsonObject_rehashMaps_27_SBTest {

    @Test
    public void testRehashMaps() throws Exception {
        // --- Arrange ---------------------------------------------------------
        JsonObject jo = new JsonObject();

        // Prepare the internal state via reflection
        // keys and items arrays
        Object[] keys = new Object[] { "first", "second" };
        Object[] items = new Object[] { 10, 20 };

        // jsonStore map (the internal map that JsonObject uses)
        Map<Object, Object> jsonStore = new HashMap<>();

        // target map – the map that should also receive the entries
        Map<Object, Object> targetMap = new HashMap<>();

        // Set a non‑zero hash to verify it gets cleared
        int initialHash = 999;

        // Use reflection to inject the fields
        setField(jo, "keys", keys);
        setField(jo, "items", items);
        setField(jo, "jsonStore", jsonStore);
        setField(jo, "target", targetMap);
        setField(jo, "hash", initialHash);

        // --- Act -------------------------------------------------------------
        jo.rehashMaps();

        // --- Assert ----------------------------------------------------------
        // 1. jsonStore now contains the transferred entries
        assertEquals(2, jsonStore.size());
        assertEquals(10, jsonStore.get("first"));
        assertEquals(20, jsonStore.get("second"));

        // 2. target map also contains the same entries
        assertEquals(2, targetMap.size());
        assertEquals(10, targetMap.get("first"));
        assertEquals(20, targetMap.get("second"));

        // 3. keys and items arrays have been cleared (null)
        assertNull(getField(jo, "keys"));
        assertNull(getField(jo, "items"));

        // 4. hash has been invalidated (reset to 0)
        assertEquals(Integer.valueOf(0), getField(jo, "hash"));
    }

    // -----------------------------------------------------------------------
    // Helper methods for reflective field access
    // -----------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return (T) f.get(target);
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
