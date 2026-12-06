package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

public class JsonObject_get_22_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // -----------------------------------------------------------------
        // Scenario 1: keys/items arrays are present – matching key returns value
        // -----------------------------------------------------------------
        Object[] keys = new Object[] { "alpha", "beta" };
        Object[] items = new Object[] { 10, 20 };

        // Use reflection to inject the private fields
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jsonObject, keys);

        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jsonObject, items);

        // Verify that a matching key yields the corresponding item
        assertEquals("When key exists in keys array, get should return matching item",
                     10, jsonObject.get("alpha"));
        // Verify that a non‑matching key yields null
        assertNull("When key does not exist in keys array, get should return null",
                   jsonObject.get("gamma"));

        // -----------------------------------------------------------------
        // Scenario 2: keys/items are null – delegate to jsonStore
        // -----------------------------------------------------------------
        // Reset keys and items to null
        keysField.set(jsonObject, null);
        itemsField.set(jsonObject, null);

        // Prepare a backing map to act as jsonStore
        Map<Object, Object> backingMap = new HashMap<>();
        backingMap.put("delta", "valueDelta");
        backingMap.put(42, "answer");

        // Inject the map into the private jsonStore field
        Field storeField = JsonObject.class.getDeclaredField("jsonStore");
        storeField.setAccessible(true);
        storeField.set(jsonObject, backingMap);

        // Verify delegation works for existing keys
        assertEquals("When jsonStore contains the key, get should delegate and return the value",
                     "valueDelta", jsonObject.get("delta"));
        assertEquals("Delegate works for non‑String keys as well",
                     "answer", jsonObject.get(42));

        // Verify delegation returns null for missing keys
        assertNull("When jsonStore does not contain the key, get should return null",
                   jsonObject.get("nonexistent"));
    }
}
