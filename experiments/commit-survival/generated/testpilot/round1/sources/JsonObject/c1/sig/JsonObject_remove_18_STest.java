package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonObject_remove_18_STest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject json = new JsonObject();
        json.put("intKey", 42);
        json.put("stringKey", "value");
        json.put("nullKey", null);

        // Verify initial state
        assertEquals("Initial size should be 3", 3, json.size());
        assertTrue("Should contain 'intKey'", json.containsKey("intKey"));
        assertTrue("Should contain 'stringKey'", json.containsKey("stringKey"));
        assertTrue("Should contain 'nullKey'", json.containsKey("nullKey"));

        // Act: remove an existing key
        Object removedInt = json.remove("intKey");

        // Assert: removal returns the correct value and updates the map
        assertEquals("Removed value should be the original integer", 42, removedInt);
        assertFalse("After removal, map should not contain 'intKey'", json.containsKey("intKey"));
        assertEquals("Size should decrease by one after removal", 2, json.size());

        // Act: remove a key whose value is null
        Object removedNull = json.remove("nullKey");

        // Assert: removal returns null (the stored value) and updates the map
        assertNull("Removed value should be null (the stored value)", removedNull);
        assertFalse("After removal, map should not contain 'nullKey'", json.containsKey("nullKey"));
        assertEquals("Size should decrease to 1 after second removal", 1, json.size());

        // Act: attempt to remove a non‑existent key
        Object removedMissing = json.remove("missingKey");

        // Assert: removal of a missing key returns null and does not change size
        assertNull("Removing a non‑existent key should return null", removedMissing);
        assertEquals("Size should remain unchanged after attempting to remove missing key", 1, json.size());
        assertTrue("Remaining key should still be present", json.containsKey("stringKey"));
        assertEquals("Remaining value should be unchanged", "value", json.get("stringKey"));
    }
}
