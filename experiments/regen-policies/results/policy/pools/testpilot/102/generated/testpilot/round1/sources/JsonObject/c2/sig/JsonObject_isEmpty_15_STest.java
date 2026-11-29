package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_15_STest {

    @Test
    public void testIsEmpty() {
        // An empty JsonObject should report true for isEmpty()
        JsonObject empty = new JsonObject();
        assertTrue("New JsonObject should be empty", empty.isEmpty());

        // Adding a key/value pair makes it non‑empty
        empty.put("name", "Cedar");
        assertFalse("JsonObject with an entry should not be empty", empty.isEmpty());

        // Removing the entry restores emptiness
        empty.remove("name");
        assertTrue("JsonObject should be empty after removing its only entry", empty.isEmpty());

        // A null value still counts as an entry
        empty.put("nullKey", null);
        assertFalse("JsonObject with a null value should not be considered empty", empty.isEmpty());

        // Clean up for completeness
        empty.clear();
        assertTrue("JsonObject should be empty after clear()", empty.isEmpty());
    }
}
