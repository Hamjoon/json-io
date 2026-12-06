package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_14_STest {

    @Test
    public void testIsEmpty() {
        // Empty JsonObject should report true
        JsonObject empty = new JsonObject();
        assertTrue("A newly created JsonObject should be empty", empty.isEmpty());

        // Adding a key/value pair should make it non‑empty
        JsonObject nonEmpty = new JsonObject();
        nonEmpty.put("name", "Cedar");
        assertFalse("JsonObject with entries should not be empty", nonEmpty.isEmpty());
    }
}
