package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_clear_21_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject json = new JsonObject();
        json.put("int", 42);
        json.put("string", "hello");
        json.put("boolean", true);

        // Verify the object is populated as expected
        assertEquals("Initial size should be 3", 3, json.size());
        assertFalse("Object should not be empty before clear", json.isEmpty());
        assertEquals(Integer.valueOf(42), json.get("int"));
        assertEquals("hello", json.get("string"));
        assertEquals(Boolean.TRUE, json.get("boolean"));

        // Act: clear the JsonObject
        json.clear();

        // Assert: the JsonObject is now empty
        assertTrue("Object should be empty after clear", json.isEmpty());
        assertEquals("Size should be 0 after clear", 0, json.size());
        assertNull("Getting a previously stored key should return null", json.get("int"));
        assertNull("Getting another previously stored key should return null", json.get("string"));
        assertNull("Getting another previously stored key should return null", json.get("boolean"));

        // Additional check: the object should accept new entries after being cleared
        json.put("newKey", "newValue");
        assertEquals("Size should be 1 after adding a new entry", 1, json.size());
        assertEquals("newValue", json.get("newKey"));
    }
}
