package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_17_SBTest {

    @Test
    public void testIsEmpty() {
        // A newly created JsonObject should be empty.
        JsonObject jsonObject = new JsonObject();
        assertTrue("A new JsonObject must be empty", jsonObject.isEmpty());

        // Adding a key/value pair makes it non‑empty.
        jsonObject.put("name", "Cedar");
        assertFalse("JsonObject with entries must not be empty", jsonObject.isEmpty());

        // Removing the entry restores emptiness.
        jsonObject.remove("name");
        assertTrue("JsonObject should be empty after removing all entries", jsonObject.isEmpty());
    }
}
