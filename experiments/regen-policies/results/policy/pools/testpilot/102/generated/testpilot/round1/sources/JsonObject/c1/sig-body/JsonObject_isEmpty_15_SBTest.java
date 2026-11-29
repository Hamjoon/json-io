package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_15_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty JsonObject and verify that isEmpty() returns true
        JsonObject empty = new JsonObject();
        assertTrue("A newly created JsonObject should be empty", empty.isEmpty());

        // Add a key/value pair and verify that isEmpty() now returns false
        empty.put("name", "Alice");
        assertFalse("JsonObject with one entry should not be empty", empty.isEmpty());

        // Remove the entry and verify that it becomes empty again
        empty.remove("name");
        assertTrue("JsonObject should be empty after removing its only entry", empty.isEmpty());

        // Add a key with a null value; size is still 1, so isEmpty() must be false
        empty.put("nullValue", null);
        assertFalse("JsonObject with a null-valued entry should not be empty", empty.isEmpty());
    }
}
