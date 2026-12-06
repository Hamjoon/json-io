package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_remove_16_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a JsonObject and populate it
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", 42);
        jsonObject.put("second", "value");

        // Act: remove an existing key
        Object removedValue = jsonObject.remove("first");

        // Assert: the returned value is the previous mapping
        assertEquals(42, removedValue);
        // The key is no longer present
        assertFalse(jsonObject.containsKey("first"));
        // Other entries remain untouched
        assertEquals("value", jsonObject.get("second"));

        // Act: attempt to remove a non‑existent key
        Object missingRemoval = jsonObject.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect the map
        assertNull(missingRemoval);
        assertFalse(jsonObject.containsKey("nonexistent"));
        assertEquals("value", jsonObject.get("second"));
    }
}
