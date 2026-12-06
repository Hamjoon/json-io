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
        // ------------------------------------------------------------
        // 1. Prepare a JsonObject with populated keys/items, a target map
        //    and an internal jsonStore.  Use reflection because the
        //    fields are not part of the public API.
        // ------------------------------------------------------------
        JsonObject jo = new JsonObject();

        // keys and items arrays
        Object[] keys   = new Object[] { "first", "second" };
        Object[] items  = new Object[] { 10, 20 };

        // internal structures
        Map<Object, Object> jsonStore = new HashMap<>();
        Map<Object, Object> targetMap = new HashMap<>();

        // set private fields via reflection
        setField(jo, "keys", keys);
        setField(jo, "items", items);
        setField(jo, "jsonStore", jsonStore);
        // the field in JsonObject is called "targetMap" (not "target")
        setField(jo, "targetMap", targetMap);
        setField(jo, "hash", "dummyHash");

        // ------------------------------------------------------------
        // 2. Invoke the method under test.
        // ------------------------------------------------------------
        jo.rehashMaps();   // package‑private, accessible from same package

        // ------------------------------------------------------------
        // 3. Verify that the entries have been moved to jsonStore and
        //    target map, that the arrays have been cleared and that the
        //    cached hash has been invalidated.
        // ------------------------------------------------------------
        assertEquals(2, jsonStore.size());
        assertEquals(10, jsonStore.get("first"));
        assertEquals(20, jsonStore.get("second"));

        assertEquals(2, targetMap.size());
        assertEquals(10, targetMap.get("first"));
        assertEquals(20, targetMap.get("second"));

        assertNull(getField(jo, "keys"));
        assertNull(getField(jo, "items"));
        assertNull(getField(jo, "hash"));

        // ------------------------------------------------------------
        // 4. Call rehashMaps again when keys/items are null – nothing
        //    should happen and no exception should be thrown.
        // ------------------------------------------------------------
        jo.rehashMaps();   // should be a no‑op

        // internal structures must stay unchanged
        assertEquals(2, jsonStore.size());
        assertEquals(2, targetMap.size());
    }

    // ----------------------------------------------------------------
    // Helper to set a private (or package‑private) field via reflection.
    // ----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    // ----------------------------------------------------------------
    // Helper to read a private (or package‑private) field via reflection.
    // ----------------------------------------------------------------
    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    // ----------------------------------------------------------------
    // Locate a field, trying the exact name first; if not found, try a
    // common alternative (e.g., "target" vs. "targetMap").
    // ----------------------------------------------------------------
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        try {
            return clazz.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            // JsonObject historically used both "target" and "targetMap"
            if ("target".equals(name)) {
                return clazz.getDeclaredField("targetMap");
            }
            if ("targetMap".equals(name)) {
                return clazz.getDeclaredField("target");
            }
            throw e;
        }
    }
}
