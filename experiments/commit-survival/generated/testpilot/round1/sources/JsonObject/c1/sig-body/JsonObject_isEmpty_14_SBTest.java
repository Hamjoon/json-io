package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_14_SBTest {

    @Test
    public void testIsEmpty() {
        // A freshly created JsonObject must report as empty.
        JsonObject json = new JsonObject();
        assertTrue("A new JsonObject should be empty", json.isEmpty());

        // Adding a key/value pair should make it non‑empty.
        json.put("key", "value");
        assertFalse("JsonObject with an entry should not be empty", json.isEmpty());

        // Removing the entry should restore the empty state.
        json.remove("key");
        assertTrue("JsonObject should be empty after removing the entry", json.isEmpty());
    }
}
