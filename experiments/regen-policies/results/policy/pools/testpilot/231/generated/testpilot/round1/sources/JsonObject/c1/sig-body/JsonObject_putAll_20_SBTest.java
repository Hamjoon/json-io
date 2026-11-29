package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link JsonObject#putAll(Map)}.
 */
public class JsonObject_putAll_20_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: a JsonObject with some pre‑existing entries
        JsonObject json = new JsonObject();
        json.put("a", 1);
        json.put("b", 2);

        // Act: putAll with a map that overwrites one key and adds a new one
        Map<String, Object> source = new HashMap<>();
        source.put("b", 20);   // should replace the existing value for "b"
        source.put("c", 3);    // new entry
        json.putAll(source);

        // Assert: the JsonObject now contains the merged content
        assertEquals("JsonObject should contain three entries after putAll", 3, json.size());
        assertEquals("Existing key 'a' should retain its original value", 1, json.get("a"));
        assertEquals("Key 'b' should be overwritten by the map's value", 20, json.get("b"));
        assertEquals("New key 'c' should be added", 3, json.get("c"));
    }
}
