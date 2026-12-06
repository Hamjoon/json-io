package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getLength_8_STest {

    @Test
    public void testGetLength() {
        // Create an empty JsonObject and verify length is zero
        JsonObject obj = new JsonObject();
        assertEquals("Empty JsonObject should have length 0", 0, obj.getLength());

        // Add two entries and verify length updates accordingly
        obj.put("first", 123);
        obj.put("second", "abc");
        assertEquals("JsonObject with two entries should have length 2", 2, obj.getLength());

        // Remove one entry and verify length decrements
        obj.remove("first");
        assertEquals("JsonObject after removing one entry should have length 1", 1, obj.getLength());

        // Ensure getLength stays in sync with the Map size method
        assertEquals("getLength should match size()", obj.size(), obj.getLength());
    }
}
