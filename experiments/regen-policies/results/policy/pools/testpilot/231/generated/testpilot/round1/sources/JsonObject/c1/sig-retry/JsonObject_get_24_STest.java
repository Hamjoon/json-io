package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_get_24_STest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with mixed‑case keys
        JsonObject json = new JsonObject();
        json.put("Name", "Alice");
        json.put("AGE", 30);
        json.put("city", "Wonderland");

        // Act & Assert: verify that getIgnoreCase is case‑insensitive for String keys
        assertEquals("Alice", json.getIgnoreCase("name"));
        assertEquals("Alice", json.getIgnoreCase("NAME"));
        assertEquals(30, json.getIgnoreCase("age"));
        assertEquals(30, json.getIgnoreCase("AgE"));
        assertEquals("Wonderland", json.getIgnoreCase("CITY"));

        // Verify normal Map behaviour for missing keys
        assertNull(json.getIgnoreCase("unknown"));
        assertNull(json.getIgnoreCase(123));   // non‑String key should return null
        assertNull(json.getIgnoreCase(null));  // null key should return null
    }
}
