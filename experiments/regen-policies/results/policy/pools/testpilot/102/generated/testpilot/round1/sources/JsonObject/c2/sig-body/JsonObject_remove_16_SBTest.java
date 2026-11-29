package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_16_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it with two entries
        JsonObject json = new JsonObject();
        json.put("first", 42);
        json.put("second", "value");

        // Act: remove an existing key
        Object removedValue = json.remove("first");

        // Assert: the returned value matches the original, and the key is no longer present
        assertEquals(42, removedValue);
        assertFalse("Key 'first' should have been removed", json.containsKey("first"));
        assertNull("Getting a removed key should return null", json.get("first"));

        // Act: attempt to remove a key that does not exist
        Object missingRemoval = json.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect other entries
        assertNull("Removing a non‑existent key should return null", missingRemoval);
        assertTrue("Other entries must remain untouched", json.containsKey("second"));
        assertEquals("value", json.get("second"));
    }
}
