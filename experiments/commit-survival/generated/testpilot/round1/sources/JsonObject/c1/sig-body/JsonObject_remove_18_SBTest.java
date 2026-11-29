package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_18_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it with known entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key1", 123);
        jsonObject.put("key2", "value");
        jsonObject.put("key3", true);

        // Verify initial state
        assertEquals("Initial size should be 3", 3, jsonObject.size());
        assertEquals("Value for key1 should be 123", 123, jsonObject.get("key1"));
        assertEquals("Value for key2 should be \"value\"", "value", jsonObject.get("key2"));
        assertEquals("Value for key3 should be true", true, jsonObject.get("key3"));

        // Act: remove an existing key
        Object removedValue = jsonObject.remove("key2");

        // Assert: remove returns the correct value and the entry is gone
        assertEquals("Removed value should be the original value for key2", "value", removedValue);
        assertNull("After removal, key2 should no longer be present", jsonObject.get("key2"));
        assertEquals("Size should decrease by one after removal", 2, jsonObject.size());

        // Act: attempt to remove a non‑existent key
        Object nonExistentRemoval = jsonObject.remove("nonexistent");

        // Assert: removing a missing key returns null and does not affect size
        assertNull("Removing a non‑existent key should return null", nonExistentRemoval);
        assertEquals("Size should remain unchanged after attempting to remove a missing key", 2, jsonObject.size());

        // Act: remove another existing key
        Object removedSecond = jsonObject.remove("key1");

        // Assert: verify correct removal and final state
        assertEquals("Removed value should be the original value for key1", 123, removedSecond);
        assertNull("After removal, key1 should no longer be present", jsonObject.get("key1"));
        assertEquals("Only one entry should remain", 1, jsonObject.size());
        assertTrue("Remaining entry should be key3", jsonObject.containsKey("key3"));
        assertEquals("Remaining entry's value should be true", true, jsonObject.get("key3"));
    }
}
