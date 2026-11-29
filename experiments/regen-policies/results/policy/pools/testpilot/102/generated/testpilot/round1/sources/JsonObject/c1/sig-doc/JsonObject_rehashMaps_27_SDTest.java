package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_27_SDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // Create a JsonObject instance
        JsonObject jo = new JsonObject();

        // Prepare a backing map that will receive the re‑hashed entries
        Map<String, Object> backingMap = new HashMap<>();

        // Use reflection to inject the private fields that rehashMaps works with
        // 1. inject the map field
        Field mapField = JsonObject.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(jo, backingMap);

        // 2. inject the keys array
        Field keysField = JsonObject.class.getDeclaredField("keys");
        keysField.setAccessible(true);
        keysField.set(jo, new String[] { "alpha", "beta" });

        // 3. inject the items array (parallel to keys)
        Field itemsField = JsonObject.class.getDeclaredField("items");
        itemsField.setAccessible(true);
        itemsField.set(jo, new Object[] { 42, "value" });

        // Invoke the package‑private rehashMaps() method
        Method rehash = JsonObject.class.getDeclaredMethod("rehashMaps");
        rehash.setAccessible(true);
        rehash.invoke(jo);

        // Verify that the backing map now contains the expected entries
        assertEquals("Map should contain two entries after rehash", 2, backingMap.size());
        assertEquals("First entry value mismatch", 42, backingMap.get("alpha"));
        assertEquals("Second entry value mismatch", "value", backingMap.get("beta"));

        // Verify that the temporary arrays have been cleared (set to null)
        assertNull("keys array should be cleared after rehash", keysField.get(jo));
        assertNull("items array should be cleared after rehash", itemsField.get(jo));
    }
}
