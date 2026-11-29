package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_16_STest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 42);
        jsonObject.put("second", "value");
        assertEquals("Pre‑condition: size should be 2", 2, jsonObject.size());

        // Act: remove an existing key
        Object removedValue = jsonObject.remove("first");

        // Assert: the returned value is correct and the key is no longer present
        assertEquals("Removed value should be the original integer", 42, removedValue);
        assertFalse("Key 'first' should no longer be present", jsonObject.containsKey("first"));
        assertEquals("Size should decrease to 1 after removal", 1, jsonObject.size());

        // Act: attempt to remove a non‑existent key
        Object missingRemoval = jsonObject.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect the map
        assertNull("Removing a missing key should return null", missingRemoval);
        assertEquals("Size should remain unchanged after removing missing key", 1, jsonObject.size());
        assertTrue("Existing key 'second' should still be present", jsonObject.containsKey("second"));
    }
}
