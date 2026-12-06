package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_17_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty JsonObject and verify isEmpty() returns true
        JsonObject emptyObj = new JsonObject();
        assertTrue("A newly created JsonObject should be empty", emptyObj.isEmpty());

        // Add a key/value pair and verify isEmpty() now returns false
        emptyObj.put("key", "value");
        assertFalse("JsonObject with entries should not be empty", emptyObj.isEmpty());

        // Remove the entry and verify it becomes empty again
        emptyObj.remove("key");
        assertTrue("JsonObject should be empty after removing all entries", emptyObj.isEmpty());
    }
}
