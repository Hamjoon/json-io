package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_17_STest {

    @Test
    public void testIsEmpty() {
        // A newly created JsonObject should report as empty
        JsonObject jsonObject = new JsonObject();
        assertTrue("New JsonObject must be empty", jsonObject.isEmpty());

        // Adding a key/value pair should make it non‑empty
        jsonObject.put("name", "Cedar");
        assertFalse("JsonObject with an entry must not be empty", jsonObject.isEmpty());

        // Removing the entry should return it to the empty state
        jsonObject.remove("name");
        assertTrue("JsonObject should be empty after removing its only entry", jsonObject.isEmpty());
    }
}
