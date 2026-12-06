package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_size_11_STest {

    @Test
    public void testSize() {
        // Empty JsonObject should have size 0
        JsonObject empty = new JsonObject();
        assertEquals("Empty JsonObject should have size 0", 0, empty.size());

        // Add three distinct entries and verify size increments correctly
        JsonObject obj = new JsonObject();
        obj.put("key1", "value1");
        obj.put("key2", 123);
        obj.put("key3", true);
        assertEquals("JsonObject should contain three entries", 3, obj.size());

        // Overwrite an existing key – size must stay the same
        obj.put("key2", 456);
        assertEquals("Overwriting an existing key must not change size", 3, obj.size());

        // Remove a key – size must decrement
        obj.remove("key1");
        assertEquals("After removal size should decrement", 2, obj.size());
    }
}
