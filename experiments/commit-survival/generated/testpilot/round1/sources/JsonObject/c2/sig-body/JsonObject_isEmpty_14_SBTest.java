package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_14_SBTest {

    @Test
    public void testIsEmpty() {
        // An instance created with the default constructor should be empty.
        JsonObject emptyObj = new JsonObject();
        assertTrue("A newly created JsonObject must be empty", emptyObj.isEmpty());

        // Adding a key/value pair should make it non‑empty.
        emptyObj.put("testKey", "testValue");
        assertFalse("JsonObject with a mapping must not be empty", emptyObj.isEmpty());

        // Removing the previously added entry should restore emptiness.
        emptyObj.remove("testKey");
        assertTrue("JsonObject should be empty after removing its only entry", emptyObj.isEmpty());
    }
}
