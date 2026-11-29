package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonObject_rehashMaps_27_SDTest {

    @Test
    public void testRehashMaps() {
        // Arrange – create a JsonObject with separate keys/items lists and a pre‑populated map
        JsonObject jo = new JsonObject();

        // the internal map that will receive the re‑hashed entries
        Map<String, Object> map = new HashMap<>();
        jo.map = map;

        // keys and items that simulate the temporary storage used during deserialization
        jo.keys = new ArrayList<>(Arrays.asList("a", "b"));
        jo.items = new ArrayList<>(Arrays.asList(10, 20));

        // an entry that already exists in the map – it must stay untouched after rehashing
        map.put("c", 30);

        // Act – invoke the package‑private rehashMaps method (test class is in the same package)
        jo.rehashMaps();

        // Assert – the map now contains the re‑hashed entries plus the original one
        assertEquals("Map should contain three entries after rehashing", 3, jo.map.size());
        assertEquals("Value for key 'a' should be 10", 10, jo.map.get("a"));
        assertEquals("Value for key 'b' should be 20", 20, jo.map.get("b"));
        assertEquals("Existing entry for key 'c' should remain 30", 30, jo.map.get("c"));

        // The temporary storage should be cleared (implementation clears them to null or empty)
        assertTrue("Keys list should be cleared after rehashing", jo.keys == null || jo.keys.isEmpty());
        assertTrue("Items list should be cleared after rehashing", jo.items == null || jo.items.isEmpty());
    }
}
