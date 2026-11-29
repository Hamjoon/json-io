package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class JsonObject_putAll_20_STest {

    @Test
    public void testPutAll() {
        // Arrange: create a JsonObject with an initial entry
        JsonObject jo = new JsonObject();
        jo.put("a", 1);

        // Prepare a map that contains a new key and a key that will overwrite the existing one
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 2);
        source.put("a", 3); // this should replace the original value for "a"

        // Act: invoke putAll
        jo.putAll(source);

        // Assert: the JsonObject now contains both entries, with "a" overwritten
        assertEquals("JsonObject should contain exactly two entries after putAll", 2, jo.size());
        assertEquals("Value for key 'a' should be overwritten by putAll", 3, jo.get("a"));
        assertEquals("Value for key 'b' should be added by putAll", 2, jo.get("b"));

        // Verify that passing a null map results in a NullPointerException
        try {
            jo.putAll(null);
            fail("Expected NullPointerException when calling putAll with null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
