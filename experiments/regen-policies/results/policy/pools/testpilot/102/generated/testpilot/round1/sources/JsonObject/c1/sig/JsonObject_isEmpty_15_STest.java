package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_15_STest {

    @Test
    public void testIsEmpty() {
        // An empty JsonObject should report true
        JsonObject empty = new JsonObject();
        assertTrue("New JsonObject should be empty", empty.isEmpty());

        // Adding a key/value pair makes it non‑empty
        JsonObject nonEmpty = new JsonObject();
        nonEmpty.put("name", "Cedar");
        assertFalse("JsonObject with an entry should not be empty", nonEmpty.isEmpty());

        // Removing the entry restores emptiness
        nonEmpty.remove("name");
        assertTrue("JsonObject should be empty after removing its only entry", nonEmpty.isEmpty());

        // A null value still counts as an entry (i.e., not empty)
        JsonObject nullValue = new JsonObject();
        nullValue.put("nullKey", null);
        assertFalse("JsonObject containing a null value should not be considered empty", nullValue.isEmpty());
    }
}
