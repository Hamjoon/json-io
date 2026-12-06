package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_clear_21_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it
        JsonObject obj = new JsonObject();
        obj.put("a", 1);
        obj.put("b", "test");

        // Pre‑condition checks
        assertEquals("Object should contain two entries before clear", 2, obj.size());
        assertTrue("Key 'a' should be present before clear", obj.containsKey("a"));
        assertTrue("Key 'b' should be present before clear", obj.containsKey("b"));
        assertEquals("Value for 'a' should be 1 before clear", 1, obj.get("a"));
        assertEquals("Value for 'b' should be 'test' before clear", "test", obj.get("b"));

        // Act: clear the JsonObject
        obj.clear();

        // Assert: object is empty and behaves like a fresh JsonObject
        assertEquals("Object should be empty after clear", 0, obj.size());
        assertTrue("Object should report empty after clear", obj.isEmpty());
        assertFalse("Key 'a' should not be present after clear", obj.containsKey("a"));
        assertFalse("Key 'b' should not be present after clear", obj.containsKey("b"));
        assertNull("Getting a removed key should return null", obj.get("a"));
        assertNull("Getting a removed key should return null", obj.get("b"));

        // The JsonObject's toString() implementation provides a diagnostic string,
        // not a JSON literal. Verify that it reflects an empty object.
        String representation = obj.toString();
        assertTrue("String representation should indicate an empty JsonObject",
                representation.startsWith("JsonObject") && representation.contains("size:0"));

        // Verify that the object can be reused after clear
        obj.put("c", 3);
        assertEquals("Object should contain one entry after re‑adding", 1, obj.size());
        assertTrue("Key 'c' should be present after re‑adding", obj.containsKey("c"));
        assertEquals("Value for 'c' should be 3 after re‑adding", 3, obj.get("c"));
    }
}
