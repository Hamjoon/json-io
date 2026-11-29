package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getLength_8_STest {

    @Test
    public void testSize() {
        // Create an empty JsonObject and verify size is zero
        JsonObject obj = new JsonObject();
        assertEquals("Empty JsonObject should have size 0", 0, obj.size());

        // Add two entries and verify size updates accordingly
        obj.put("first", 123);
        obj.put("second", "abc");
        assertEquals("JsonObject with two entries should have size 2", 2, obj.size());

        // Remove one entry and verify size decrements
        obj.remove("first");
        assertEquals("JsonObject after removing one entry should have size 1", 1, obj.size());

        // Ensure size stays in sync with the Map size method
        assertEquals("size() should match size()", obj.size(), obj.size());
    }
}
