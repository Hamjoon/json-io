package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_18_STest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it with known entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 100);
        jsonObject.put("second", "value");
        jsonObject.put("third", true);

        // Verify initial state
        assertEquals("Initial size should be 3", 3, jsonObject.size());
        assertTrue(jsonObject.containsKey("first"));
        assertTrue(jsonObject.containsKey("second"));
        assertTrue(jsonObject.containsKey("third"));

        // Act: remove an existing key
        Object removedValue = jsonObject.remove("second");

        // Assert: the returned value matches the original, size is decremented, and key is gone
        assertEquals("Removed value should be the original associated value", "value", removedValue);
        assertFalse("Key 'second' should no longer be present", jsonObject.containsKey("second"));
        assertEquals("Size should be reduced to 2 after removal", 2, jsonObject.size());

        // Act: attempt to remove a non‑existent key
        Object nonExistentRemoval = jsonObject.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect size
        assertNull("Removing a non‑existent key should return null", nonExistentRemoval);
        assertEquals("Size should remain unchanged after attempting to remove a missing key", 2, jsonObject.size());

        // Act: remove a null key (JsonObject permits null keys like a regular map)
        jsonObject.put(null, "nullKey");
        assertTrue(jsonObject.containsKey(null));
        Object nullKeyRemoval = jsonObject.remove(null);

        // Assert: null key removal behaves like a normal map entry removal
        assertEquals("Removed value for null key should match", "nullKey", nullKeyRemoval);
        assertFalse("Null key should no longer be present", jsonObject.containsKey(null));
        assertEquals("Final size should be 2 after all removals", 2, jsonObject.size());
    }
}
