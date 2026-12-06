package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_size_9_STest {

    @Test
    public void testSize() {
        // Empty JsonObject should have size 0
        JsonObject empty = new JsonObject();
        assertEquals("New JsonObject should be empty", 0, empty.size());

        // Adding entries should increase size accordingly
        empty.put("first", "value1");
        empty.put("second", 42);
        empty.put("third", null); // null values are still entries
        assertEquals("JsonObject should contain three entries", 3, empty.size());

        // Removing an entry should decrease size
        empty.remove("second");
        assertEquals("After removal, JsonObject should contain two entries", 2, empty.size());

        // Re‑adding a previously removed key should increase size again
        empty.put("second", "newValue");
        assertEquals("Re‑adding a key should bring size back to three", 3, empty.size());

        // Clearing all entries should reset size to 0
        empty.clear();
        assertEquals("After clear, JsonObject should be empty again", 0, empty.size());
    }
}
