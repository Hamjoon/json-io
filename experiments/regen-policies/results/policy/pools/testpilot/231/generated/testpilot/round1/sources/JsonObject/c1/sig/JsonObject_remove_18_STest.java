package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_18_STest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject with two entries
        JsonObject json = new JsonObject();
        json.put("first", 42);
        json.put("second", "value");

        // Pre‑condition checks
        assertEquals("Initial size should be 2", 2, json.size());
        assertEquals("Value for 'first' should be 42", 42, json.get("first"));
        assertEquals("Value for 'second' should be 'value'", "value", json.get("second"));

        // Act: remove an existing key
        Object removed = json.remove("first");

        // Assert: the removed value is returned and the map is updated
        assertEquals("Removed value should be the original value", 42, removed);
        assertNull("Key 'first' should no longer be present", json.get("first"));
        assertEquals("Size should decrease to 1 after removal", 1, json.size());

        // Act: attempt to remove a non‑existent key
        Object missing = json.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect size
        assertNull("Removing a non‑existent key should return null", missing);
        assertEquals("Size should remain unchanged after removing missing key", 1, json.size());

        // Act: remove the remaining key
        Object lastRemoved = json.remove("second");

        // Assert: map becomes empty
        assertEquals("Removed value should be the original value", "value", lastRemoved);
        assertTrue("JsonObject should be empty after removing all entries", json.isEmpty());
    }
}
