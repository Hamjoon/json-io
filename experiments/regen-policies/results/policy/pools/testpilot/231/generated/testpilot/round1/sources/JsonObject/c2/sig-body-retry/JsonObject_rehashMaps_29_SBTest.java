package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_29_SBTest {

    @Test
    public void testRehashMaps() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal rehash: keys/items are present, target is a map.
        // -----------------------------------------------------------------
        JsonObject jo = new JsonObject();

        // Access private fields via reflection
        Field keysField = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");
        Field jsonStoreField = JsonObject.class.getDeclaredField("jsonStore");
        // The field that holds the target map is named differently in different
        // versions of json‑io (e.g., "target" or "map"). Resolve it dynamically.
        Field targetField;
        try {
            targetField = JsonObject.class.getDeclaredField("target");
        } catch (NoSuchFieldException e) {
            targetField = JsonObject.class.getDeclaredField("map");
        }
        Field hashField = JsonObject.class.getDeclaredField("hash");

        keysField.setAccessible(true);
        itemsField.setAccessible(true);
        jsonStoreField.setAccessible(true);
        targetField.setAccessible(true);
        hashField.setAccessible(true);

        // Prepare data
        Object[] keys = new Object[]{"a", "b"};
        Object[] items = new Object[]{1, 2};

        Map<Object, Object> jsonStore = new HashMap<>();
        Map<Object, Object> targetMap = new HashMap<>();

        // Populate fields
        keysField.set(jo, keys);
        itemsField.set(jo, items);
        jsonStoreField.set(jo, jsonStore);
        targetField.set(jo, targetMap);
        hashField.set(jo, Integer.valueOf(123)); // some pre‑existing hash

        // Execute the method under test
        jo.rehashMaps();

        // Verify that entries were transferred to both maps
        assertEquals(2, jsonStore.size());
        assertEquals(1, jsonStore.get("a"));
        assertEquals(2, jsonStore.get("b"));

        assertEquals(2, targetMap.size());
        assertEquals(1, targetMap.get("a"));
        assertEquals(2, targetMap.get("b"));

        // Verify that the internal arrays were cleared
        assertNull(keysField.get(jo));
        assertNull(itemsField.get(jo));

        // Verify that the cached hash was invalidated
        assertNull(hashField.get(jo));

        // -----------------------------------------------------------------
        // 2) Early‑exit case: keys and items are null – nothing should happen.
        // -----------------------------------------------------------------
        // Reset fields for the second scenario
        keysField.set(jo, null);
        itemsField.set(jo, null);
        jsonStore = new HashMap<>();
        jsonStoreField.set(jo, jsonStore);
        hashField.set(jo, Integer.valueOf(999)); // new hash value

        // Call again – should return immediately
        jo.rehashMaps();

        // Ensure no modifications occurred
        assertTrue(jsonStore.isEmpty());
        assertEquals(Integer.valueOf(999), hashField.get(jo));
    }
}
