package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_29_SBDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // Create a JsonObject instance (uses the default constructor)
        JsonObject jsonObject = new JsonObject();

        // Prepare test data
        Object[] keys = new Object[] { "first", "second", "third" };
        Object[] items = new Object[] { 10, 20, 30 };

        // Internal structures that JsonObject expects
        Map<Object, Object> jsonStore = new HashMap<>();
        Map<Object, Object> targetMap = new HashMap<>();

        // Use reflection to inject the fields that rehashMaps() works with
        setField(jsonObject, "keys", keys);
        setField(jsonObject, "items", items);
        setField(jsonObject, "jsonStore", jsonStore);
        setField(jsonObject, "target", targetMap);
        // Ensure hash is non‑null to verify it gets cleared (hash is an Integer, not Object)
        setField(jsonObject, "hash", Integer.valueOf(123));

        // Call the method under test (package‑private, accessible because test is in same package)
        jsonObject.rehashMaps();

        // ---- Assertions ---------------------------------------------------------

        // 1. All entries must be present in jsonStore
        assertEquals(3, jsonStore.size());
        assertEquals(10, jsonStore.get("first"));
        assertEquals(20, jsonStore.get("second"));
        assertEquals(30, jsonStore.get("third"));

        // 2. All entries must be present in the target map
        assertEquals(3, targetMap.size());
        assertEquals(10, targetMap.get("first"));
        assertEquals(20, targetMap.get("second"));
        assertEquals(30, targetMap.get("third"));

        // 3. The internal arrays must be cleared (set to null)
        assertNull(getField(jsonObject, "keys"));
        assertNull(getField(jsonObject, "items"));

        // 4. The cached hash must be cleared
        assertNull(getField(jsonObject, "hash"));
    }

    /** Helper to set a (possibly private) field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to read a (possibly private) field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Walks the class hierarchy to locate a field with the given name. */
    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + cls);
    }
}
