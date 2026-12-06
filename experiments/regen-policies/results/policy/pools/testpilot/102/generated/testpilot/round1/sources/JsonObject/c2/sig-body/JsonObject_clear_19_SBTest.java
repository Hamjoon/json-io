package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonObject#clear()}.
 */
public class JsonObject_clear_19_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject json = new JsonObject();
        json.put("name", "Cedar");
        json.put("age", 42);
        json.put("active", true);
        json.put("nested", new JsonObject());

        // Verify the object is populated as expected
        assertEquals("Initial size should be 4", 4, json.size());
        assertTrue("Should contain key 'name'", json.containsKey("name"));
        assertEquals("Cedar", json.get("name"));
        assertTrue("Should contain key 'age'", json.containsKey("age"));
        assertEquals(42, json.get("age"));
        assertTrue("Should contain key 'active'", json.containsKey("active"));
        assertEquals(true, json.get("active"));
        assertTrue("Should contain key 'nested'", json.containsKey("nested"));
        assertTrue(json.get("nested") instanceof JsonObject);

        // Act: clear the JsonObject
        json.clear();

        // Assert: the JsonObject should now be empty and behave like a fresh instance
        assertEquals("Size after clear should be 0", 0, json.size());
        assertTrue("JsonObject should be empty after clear", json.isEmpty());
        assertFalse("Should not contain any previous keys", json.containsKey("name"));
        assertNull("Getting a removed key should return null", json.get("age"));

        // Adding a new entry after clear should work normally
        json.put("newKey", "newValue");
        assertEquals("Size after adding one entry should be 1", 1, json.size());
        assertEquals("newValue", json.get("newKey"));
    }
}
