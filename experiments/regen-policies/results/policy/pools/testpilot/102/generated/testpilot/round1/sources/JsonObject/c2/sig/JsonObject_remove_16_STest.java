package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_16_STest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it with known entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 100);
        jsonObject.put("second", "value");
        jsonObject.put("third", true);

        // Act & Assert: remove an existing key and verify the returned value
        Object removedFirst = jsonObject.remove("first");
        assertEquals("Removing an existing key should return its associated value", 100, removedFirst);
        assertFalse("The key should no longer be present after removal", jsonObject.containsKey("first"));
        assertEquals("Size should decrease by one after successful removal", 2, jsonObject.size());

        // Act & Assert: attempt to remove a non‑existent key and verify the result is null
        Object removedMissing = jsonObject.remove("nonexistent");
        assertNull("Removing a missing key should return null", removedMissing);
        assertEquals("Size must remain unchanged when removing a missing key", 2, jsonObject.size());

        // Act & Assert: remove another existing key and verify map state
        Object removedSecond = jsonObject.remove("second");
        assertEquals("Removing another existing key should return its value", "value", removedSecond);
        assertFalse(jsonObject.containsKey("second"));
        assertEquals(1, jsonObject.size());

        // Finally, ensure the remaining entry is still correct
        assertTrue(jsonObject.containsKey("third"));
        assertEquals(true, jsonObject.get("third"));
    }
}
