package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class JsonObject_putAll_18_STest {

    @Test
    public void testPutAll() {
        // Arrange: create a JsonObject with initial entries
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", 2);

        // Prepare a map to be merged – one key overlaps, one is new
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // should overwrite existing value
        source.put("c", 3);   // new entry

        // Act: merge the map into the JsonObject
        jo.putAll(source);

        // Assert: verify that the JsonObject now contains the correct data
        assertEquals("JsonObject should contain three entries after putAll", 3, jo.size());
        assertEquals("Existing key 'a' should retain its original value", Integer.valueOf(1), jo.get("a"));
        assertEquals("Key 'b' should be overwritten by the source map", Integer.valueOf(20), jo.get("b"));
        assertEquals("New key 'c' should be added", Integer.valueOf(3), jo.get("c"));

        // Also verify that a null argument results in a NullPointerException
        try {
            jo.putAll(null);
            fail("Expected NullPointerException when putAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
