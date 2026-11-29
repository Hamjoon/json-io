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
        // Arrange: create a JsonObject with some initial entries
        JsonObject jo = new JsonObject();
        jo.put("a", 1);
        jo.put("b", 2);

        // Prepare a map that will add a new entry and overwrite an existing one
        Map<String, Integer> source = new HashMap<>();
        source.put("b", 20); // should overwrite the existing value for key "b"
        source.put("c", 3);  // new entry

        // Act: invoke putAll
        jo.putAll(source);

        // Assert: the JsonObject now contains the merged contents
        assertEquals("JsonObject should contain three keys after putAll", 3, jo.size());
        assertEquals("Value for key 'a' should remain unchanged", Integer.valueOf(1), jo.get("a"));
        assertEquals("Value for key 'b' should be overwritten by source map", Integer.valueOf(20), jo.get("b"));
        assertEquals("Value for key 'c' should be added from source map", Integer.valueOf(3), jo.get("c"));
    }
}
