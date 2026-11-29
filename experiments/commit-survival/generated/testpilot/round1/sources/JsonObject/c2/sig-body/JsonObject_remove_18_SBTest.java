package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#remove(Object)}.
 */
public class JsonObject_remove_18_SBTest {

    @Test
    public void testRemove() throws Exception {
        // Arrange: create a JsonObject and populate it with two entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("first", "value1");
        jsonObject.put("second", "value2");

        // Verify initial state
        assertEquals("value1", jsonObject.get("first"));
        assertEquals("value2", jsonObject.get("second"));

        // Act: remove an existing key
        Object removed = jsonObject.remove("first");

        // Assert: the returned value is the previous mapping
        assertEquals("value1", removed);
        // The key is no longer present
        assertNull(jsonObject.get("first"));
        // The other key is still present
        assertEquals("value2", jsonObject.get("second"));

        // Verify that the internal hash field has been cleared (set to null)
        Field hashField = JsonObject.class.getDeclaredField("hash");
        hashField.setAccessible(true);
        assertNull("hash field should be null after remove()", hashField.get(jsonObject));

        // Act: attempt to remove a non‑existent key
        Object notPresent = jsonObject.remove("nonexistent");

        // Assert: removal of a missing key returns null and does not affect existing entries
        assertNull(notPresent);
        assertEquals("value2", jsonObject.get("second"));
        // hash should be cleared again
        assertNull(hashField.get(jsonObject));
    }
}
