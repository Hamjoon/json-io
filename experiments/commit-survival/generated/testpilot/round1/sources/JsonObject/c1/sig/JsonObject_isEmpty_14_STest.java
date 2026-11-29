package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_14_STest {

    @Test
    public void testIsEmpty() {
        // A newly created JsonObject should be empty
        JsonObject emptyObj = new JsonObject();
        assertTrue("New JsonObject must be empty", emptyObj.isEmpty());

        // Adding a key/value pair makes it non‑empty
        emptyObj.put("name", "Cedar");
        assertFalse("JsonObject with an entry must not be empty", emptyObj.isEmpty());

        // Removing the entry restores emptiness
        emptyObj.remove("name");
        assertTrue("JsonObject should be empty after removing its only entry", emptyObj.isEmpty());

        // Adding multiple entries and clearing them all
        emptyObj.put("a", 1);
        emptyObj.put("b", 2);
        emptyObj.put("c", 3);
        assertFalse("JsonObject with several entries must not be empty", emptyObj.isEmpty());

        emptyObj.clear();
        assertTrue("JsonObject must be empty after clear()", emptyObj.isEmpty());
    }
}
