package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_isEmpty_15_SBTest {

    @Test
    public void testIsEmpty() {
        // A newly created JsonObject should report as empty
        JsonObject obj = new JsonObject();
        assertTrue("New JsonObject should be empty", obj.isEmpty());

        // Adding a key/value pair should make it non‑empty
        obj.put("name", "Cedar");
        assertFalse("JsonObject with an entry should not be empty", obj.isEmpty());

        // Removing the entry should return it to the empty state
        obj.remove("name");
        assertTrue("JsonObject after removal should be empty again", obj.isEmpty());
    }
}
