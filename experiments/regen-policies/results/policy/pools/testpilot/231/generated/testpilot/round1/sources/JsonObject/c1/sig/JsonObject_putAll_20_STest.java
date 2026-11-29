package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#putAll(Map)}.
 */
public class JsonObject_putAll_20_STest {

    @Test
    public void testPutAll() {
        // Arrange: create a JsonObject with an initial entry
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key1", "value1");

        // Create a map that will be merged into the JsonObject.
        // It contains a new key and a key that already exists in the JsonObject.
        Map<String, String> sourceMap = new HashMap<>();
        sourceMap.put("key2", "value2");   // new entry
        sourceMap.put("key1", "newValue"); // should overwrite existing entry

        // Act: invoke putAll
        jsonObject.putAll(sourceMap);

        // Assert: the JsonObject should now contain both keys,
        // and the value for the overlapping key should be the one from sourceMap.
        assertEquals("JsonObject should contain exactly two entries after putAll", 2, jsonObject.size());
        assertEquals("Overwritten value for key1 is incorrect", "newValue", jsonObject.get("key1"));
        assertEquals("Value for key2 is missing or incorrect", "value2", jsonObject.get("key2"));
    }
}
