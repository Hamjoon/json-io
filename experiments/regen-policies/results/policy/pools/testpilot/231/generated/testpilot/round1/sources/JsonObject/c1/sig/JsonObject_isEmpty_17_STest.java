package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_17_STest {

    @Test
    public void testIsEmpty() {
        // A newly created JsonObject should be empty
        JsonObject json = new JsonObject();
        assertTrue("New JsonObject must be empty", json.isEmpty());

        // Adding a key/value pair makes it non‑empty
        json.put("key", "value");
        assertFalse("JsonObject with an entry must not be empty", json.isEmpty());

        // Removing the entry restores emptiness
        json.remove("key");
        assertTrue("JsonObject should be empty after removing the only entry", json.isEmpty());

        // Adding multiple entries and clearing them also results in empty
        json.put("a", 1);
        json.put("b", 2);
        json.put("c", 3);
        assertFalse("JsonObject with multiple entries must not be empty", json.isEmpty());

        json.clear();
        assertTrue("JsonObject must be empty after clear()", json.isEmpty());
    }
}
