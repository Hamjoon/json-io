package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.Map;

/**
 * Tests for {@link JsonObject#clear()}.
 */
public class JsonObject_clear_21_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);
        json.put("active", true);
        json.put("nested", new JsonObject());

        // Pre‑condition checks
        assertEquals("Pre‑condition: size should be 4", 4, json.size());
        assertFalse("Pre‑condition: should not be empty", json.isEmpty());
        assertEquals("Alice", json.get("name"));
        assertEquals(30, json.get("age"));
        assertEquals(true, json.get("active"));
        assertTrue(json.get("nested") instanceof JsonObject);

        // Act: clear the JsonObject
        json.clear();

        // Assert: the JsonObject is now empty
        assertEquals("After clear: size should be 0", 0, json.size());
        assertTrue("After clear: should be empty", json.isEmpty());

        // All previously stored keys should now return null
        assertNull(json.get("name"));
        assertNull(json.get("age"));
        assertNull(json.get("active"));
        assertNull(json.get("nested"));

        // Iterator should have no elements
        Iterator<Map.Entry<String, Object>> it = json.entrySet().iterator();
        assertFalse("Iterator should have no elements after clear", it.hasNext());

        // Calling clear again on an already empty JsonObject should not throw
        json.clear();
        assertEquals(0, json.size());
        assertTrue(json.isEmpty());
    }
}
