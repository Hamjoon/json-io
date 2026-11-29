package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#putAll(Map)}.
 */
public class JsonObject_putAll_18_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a JsonObject with some initial entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("a", 1);
        jsonObject.put("b", 2);

        // Create a map that will be merged into the JsonObject
        Map<String, Integer> sourceMap = new HashMap<>();
        sourceMap.put("b", 20); // same key as existing – should overwrite
        sourceMap.put("c", 3);   // new key – should be added

        // Act: invoke putAll
        jsonObject.putAll(sourceMap);

        // Assert: size reflects the union of keys (no duplicates)
        assertEquals("JsonObject should contain three keys after putAll", 3, jsonObject.size());

        // Existing key that was not overwritten retains its original value
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), jsonObject.get("a"));

        // Existing key that was present in the source map should be overwritten
        assertEquals("Value for key 'b' should be overwritten by source map", Integer.valueOf(20), jsonObject.get("b"));

        // New key from the source map should be present
        assertEquals("Value for key 'c' should be added from source map", Integer.valueOf(3), jsonObject.get("c"));

        // Verify that the JsonObject still behaves like a Map for containsKey
        assertTrue("JsonObject should contain key 'a'", jsonObject.containsKey("a"));
        assertTrue("JsonObject should contain key 'b'", jsonObject.containsKey("b"));
        assertTrue("JsonObject should contain key 'c'", jsonObject.containsKey("c"));
    }
}
