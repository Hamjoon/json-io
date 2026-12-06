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
        // Create a fresh JsonObject instance
        JsonObject jo = new JsonObject();

        // Prepare the internal structures via reflection
        // 1. keys array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] keys = new Object[] { "first", "second" };
        keysField.set(jo, keys);

        // 2. items array
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { 10, 20 };
        itemsField.set(jo, items);

        // 3. map that will receive the re‑hashed entries
        Field mapField = JsonObject.class.getDeclaredField("map");
        mapField.setAccessible(true);
        Map<String, Object> targetMap = new HashMap<>();
        mapField.set(jo, targetMap);

        // Ensure the map is empty before rehashing
        assertTrue("Map should be empty before rehash", targetMap.isEmpty());

        // Invoke the method under test
        jo.rehashMaps();

        // Verify that the map now contains the expected entries
        assertEquals("Map should contain two entries after rehash", 2, targetMap.size());
        assertEquals("Value for key 'first' should be 10", 10, targetMap.get("first"));
        assertEquals("Value for key 'second' should be 20", 20, targetMap.get("second"));

        // Verify that the internal arrays have been cleared (set to null) by rehashMaps
        assertNull("Keys array should be cleared after rehash", keysField.get(jo));
        assertNull("Items array should be cleared after rehash", itemsField.get(jo));
    }
}
