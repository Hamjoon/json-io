package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_27_SBDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // ---------- Scenario 1: keys/items are present ----------
        JsonObject jo = new JsonObject();

        // Prepare internal state via reflection
        Field keysField   = JsonObject.class.getDeclaredField("keys");
        Field itemsField  = JsonObject.class.getDeclaredField("items");
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        Field targetField = JsonObject.class.getDeclaredField("target");
        Field hashField   = JsonObject.class.getDeclaredField("hash");

        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        jsonStoreField.setAccessible(true);
        targetField.setAccessible(true);
        hashField.setAccessible(true);

        Object[] keys   = new Object[] { "first", "second" };
        Object[] items  = new Object[] { 10, 20 };
        Map<Object, Object> jsonStore = new HashMap<>();
        Map<Object, Object> targetMap  = new HashMap<>();
        Integer initialHash = 12345;

        keysField.set(jo, keys);
        itemsField.set(jo, items);
        jsonStoreField.set(jo, jsonStore);
        targetField.set(jo, targetMap);
        hashField.set(jo, initialHash);

        // invoke the method under test
        jo.rehashMaps();

        // Verify that entries have been transferred to jsonStore and target map
        assertEquals(2, jsonStore.size());
        assertEquals(10, jsonStore.get("first"));
        assertEquals(20, jsonStore.get("second"));

        assertEquals(2, targetMap.size());
        assertEquals(10, targetMap.get("first"));
        assertEquals(20, targetMap.get("second"));

        // Verify that the arrays have been cleared and hash invalidated
        assertNull(keysField.get(jo));
        assertNull(itemsField.get(jo));
        assertNull(hashField.get(jo));

        // ---------- Scenario 2: keys/items are null (early return) ----------
        JsonObject jo2 = new JsonObject();

        // set up a different state where keys/items are null
        Map<Object, Object> jsonStore2 = new HashMap<>();
        jsonStore2.put("existing", "value");
        Map<Object, Object> targetMap2 = new HashMap<>();
        targetMap2.put("existing", "value");
        Integer hashBefore = 777;

        keysField.set(jo2, null);
        itemsField.set(jo2, null);
        jsonStoreField.set(jo2, jsonStore2);
        targetField.set(jo2, targetMap2);
        hashField.set(jo2, hashBefore);

        // invoke again – should be a no‑op
        jo2.rehashMaps();

        // Ensure nothing changed
        assertEquals(1, jsonStore2.size());
        assertEquals("value", jsonStore2.get("existing"));
        assertEquals(1, targetMap2.size());
        assertEquals("value", targetMap2.get("existing"));
        assertEquals(hashBefore, hashField.get(jo2));
    }
}
