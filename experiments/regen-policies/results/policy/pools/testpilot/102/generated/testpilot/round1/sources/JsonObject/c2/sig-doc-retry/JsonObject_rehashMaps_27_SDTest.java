package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonObject_rehashMaps_27_SDTest {

    @Test
    public void testRehashMaps() throws Exception {
        // Arrange – create a JsonObject instance
        JsonObject jo = new JsonObject();

        // Use reflection to set the private fields that rehashMaps works with
        Field mapField   = JsonObject.class.getDeclaredField("map");
        Field keysField  = JsonObject.class.getDeclaredField("keys");
        Field itemsField = JsonObject.class.getDeclaredField("items");

        mapField.setAccessible(true);
        keysField.setAccessible(true);
        itemsField.setAccessible(true);

        // the internal map that will receive the re‑hashed entries
        Map<String, Object> internalMap = new HashMap<>();
        mapField.set(jo, internalMap);

        // keys and items that simulate the temporary storage used during deserialization
        List<String> keys   = new ArrayList<>(Arrays.asList("a", "b"));
        List<Object> items  = new ArrayList<>(Arrays.asList(10, 20));
        keysField.set(jo, keys);
        itemsField.set(jo, items);

        // an entry that already exists in the map – it must stay untouched after rehashing
        internalMap.put("c", 30);

        // Act – invoke the package‑private rehashMaps method (test class is in the same package)
        jo.rehashMaps();

        // Retrieve the map again (it is the same instance we supplied)
        @SuppressWarnings("unchecked")
        Map<String, Object> resultMap = (Map<String, Object>) mapField.get(jo);

        // Assert – the map now contains the re‑hashed entries plus the original one
        assertEquals("Map should contain three entries after rehashing", 3, resultMap.size());
        assertEquals("Value for key 'a' should be 10", 10, resultMap.get("a"));
        assertEquals("Value for key 'b' should be 20", 20, resultMap.get("b"));
        assertEquals("Existing entry for key 'c' should remain 30", 30, resultMap.get("c"));

        // The temporary storage should be cleared (implementation clears them to null or empty)
        Object clearedKeys   = keysField.get(jo);
        Object clearedItems  = itemsField.get(jo);
        assertTrue("Keys list should be cleared after rehashing",
                clearedKeys == null || ((Collection<?>) clearedKeys).isEmpty());
        assertTrue("Items list should be cleared after rehashing",
                clearedItems == null || ((Collection<?>) clearedItems).isEmpty());
    }
}
