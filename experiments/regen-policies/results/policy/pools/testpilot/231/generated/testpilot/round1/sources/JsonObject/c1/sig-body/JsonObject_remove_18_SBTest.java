package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_18_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it with some entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key1", 123);
        jsonObject.put("key2", "value2");

        // Act: remove an existing key
        Object removedValue = jsonObject.remove("key1");

        // Assert: the returned value matches the stored value
        assertEquals(123, removedValue);
        // The key should no longer be present
        assertFalse(jsonObject.containsKey("key1"));
        // Other keys should remain unaffected
        assertTrue(jsonObject.containsKey("key2"));
        assertEquals("value2", jsonObject.get("key2"));

        // Act: attempt to remove a non‑existent key
        Object nonExistentRemoval = jsonObject.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect the map
        assertNull(nonExistentRemoval);
        assertTrue(jsonObject.containsKey("key2"));
    }
}
