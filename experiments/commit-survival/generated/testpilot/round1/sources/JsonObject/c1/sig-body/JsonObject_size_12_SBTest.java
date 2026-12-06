package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_size_12_SBTest {

    @Test
    public void testSize() {
        // Empty JsonObject should report size 0
        JsonObject empty = new JsonObject();
        assertEquals("Empty JsonObject should have size 0", 0, empty.size());

        // Add a single entry and verify size increments
        JsonObject single = new JsonObject();
        single.put("key1", "value1");
        assertEquals("JsonObject with one entry should have size 1", 1, single.size());

        // Add multiple entries of different types
        JsonObject many = new JsonObject();
        many.put("int", 42);
        many.put("string", "hello");
        many.put("boolean", true);
        many.put("null", null);
        many.put("object", new JsonObject()); // nested JsonObject
        assertEquals("JsonObject with five entries should have size 5", 5, many.size());

        // Ensure that adding a duplicate key does not increase size
        many.put("int", 100); // overwrite existing key
        assertEquals("Overwriting an existing key should not change size", 5, many.size());
    }
}
