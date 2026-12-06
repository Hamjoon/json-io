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

        // Add two entries and verify size increments correctly
        empty.put("first", 123);
        empty.put("second", "value");
        assertEquals("JsonObject should have size 2 after two puts", 2, empty.size());

        // Remove one entry and verify size decrements
        empty.remove("first");
        assertEquals("JsonObject should have size 1 after removing one entry", 1, empty.size());

        // Clear all entries and verify size returns to 0
        empty.clear();
        assertEquals("JsonObject should have size 0 after clear()", 0, empty.size());
    }
}
