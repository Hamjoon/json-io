package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_29_SDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // Create a fresh JsonObject instance
        JsonObject jo = new JsonObject();

        // 1. Populate the internal keys array via reflection
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        Object[] keys = new Object[] { "first", "second" };
        keysField.set(jo, keys);

        // 2. Populate the internal items array via reflection
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        Object[] items = new Object[] { 10, 20 };
        itemsField.set(jo, items);

        // At this point the JsonObject should not yet expose any entries
        assertTrue("JsonObject should appear empty before rehash", jo.isEmpty());

        // Invoke the method under test
        jo.rehashMaps();

        // After rehashing the JsonObject should behave like a normal map
        assertEquals("Map should contain two entries after rehash", 2, jo.size());
        assertEquals("Value for key 'first' should be 10", 10, Objects.requireNonNull(jo.get("first")));
        assertEquals("Value for key 'second' should be 20", 20, Objects.requireNonNull(jo.get("second")));

        // Verify that the internal arrays have been cleared (set to null) by rehashMaps
        assertNull("Keys array should be cleared after rehash", keysField.get(jo));
        assertNull("Items array should be cleared after rehash", itemsField.get(jo));
    }
}
