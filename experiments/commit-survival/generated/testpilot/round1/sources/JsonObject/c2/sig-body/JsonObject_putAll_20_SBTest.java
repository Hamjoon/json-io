package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#putAll(Map)}.
 */
public class JsonObject_putAll_20_SBTest {

    @Test
    public void testPutAll() {
        // Arrange: create a JsonObject with an initial entry
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key1", "value1");

        // Prepare a map that will add a new entry and overwrite the existing one
        Map<String, Object> source = new HashMap<>();
        source.put("key2", 42);          // new entry
        source.put("key1", "newValue");  // overwrite entry

        // Act: invoke putAll
        jsonObject.putAll(source);

        // Assert: the JsonObject now contains both entries
        assertEquals("JsonObject should contain exactly two entries after putAll", 2, jsonObject.size());

        // The original key should have been overwritten
        assertEquals("newValue", jsonObject.get("key1"));

        // The new key should be present with the correct value
        assertEquals(42, jsonObject.get("key2"));

        // Verify that calling putAll with an empty map does not change the content
        Map<String, Object> empty = new HashMap<>();
        jsonObject.putAll(empty);
        assertEquals("Size should remain unchanged after putting an empty map", 2, jsonObject.size());
        assertEquals("newValue", jsonObject.get("key1"));
        assertEquals(42, jsonObject.get("key2"));
    }
}
