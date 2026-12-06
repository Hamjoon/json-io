package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_size_12_STest {

    @Test
    public void testSize() {
        // Verify size on an empty JsonObject
        JsonObject empty = new JsonObject();
        assertEquals("Empty JsonObject should have size 0", 0, empty.size());

        // Add entries and verify size increments correctly
        JsonObject obj = new JsonObject();
        obj.put("key1", 123);
        obj.put("key2", "value");
        obj.put("key3", true);
        assertEquals("JsonObject should report correct size after adding entries", 3, obj.size());

        // Remove an entry and verify size decrements
        obj.remove("key2");
        assertEquals("JsonObject size should decrease after removal", 2, obj.size());
    }
}
