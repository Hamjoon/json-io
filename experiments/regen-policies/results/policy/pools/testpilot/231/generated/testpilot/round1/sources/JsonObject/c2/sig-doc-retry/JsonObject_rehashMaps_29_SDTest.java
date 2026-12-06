package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_29_SDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // Arrange – create a JsonObject and inject the internal state that rehashMaps() works on
        JsonObject jsonObject = new JsonObject();

        // keys and items that would normally be populated during deserialization
        Object[] keys = new Object[]{"first", "second"};
        Object[] items = new Object[]{123, "abc"};

        // jsonStore is the only internal map that JsonObject actually holds
        Map<String, Object> jsonStore = new HashMap<>();

        // Use reflection to set the private fields
        setField(jsonObject, "keys", keys);
        setField(jsonObject, "items", items);
        setField(jsonObject, "jsonStore", jsonStore);

        // Act – invoke the method under test
        jsonObject.rehashMaps();

        // Assert – the JsonObject itself (as a Map) and jsonStore should now contain the key/value pairs
        @SuppressWarnings("unchecked")
        Map<String, Object> resultingJsonStore = (Map<String, Object>) getField(jsonObject, "jsonStore");
        Object[] resultingKeys = (Object[]) getField(jsonObject, "keys");
        Object[] resultingItems = (Object[]) getField(jsonObject, "items");

        // JsonObject extends Map, so it should contain the entries directly
        assertEquals(2, jsonObject.size());
        assertEquals(123, jsonObject.get("first"));
        assertEquals("abc", jsonObject.get("second"));

        // jsonStore should be populated in the same way
        assertEquals(2, resultingJsonStore.size());
        assertEquals(123, resultingJsonStore.get("first"));
        assertEquals("abc", resultingJsonStore.get("second"));

        // After rehashing the temporary arrays should be cleared
        assertNull(resultingKeys);
        assertNull(resultingItems);
    }

    // -------------------------------------------------------------------------
    // Helper methods for reflective field access
    // -------------------------------------------------------------------------

    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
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
