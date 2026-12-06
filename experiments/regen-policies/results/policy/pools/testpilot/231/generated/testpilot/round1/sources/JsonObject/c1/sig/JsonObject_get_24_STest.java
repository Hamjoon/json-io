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

        // Act & Assert: verify that get is case‑insensitive for String keys
        assertEquals("Alice", json.get("name"));
        assertEquals("Alice", json.get("NAME"));
        assertEquals(30, json.get("age"));
        assertEquals(30, json.get("AgE"));
        assertEquals("Wonderland", json.get("CITY"));

        // Verify normal Map behaviour for missing keys
        assertNull(json.get("unknown"));
        assertNull(json.get(123));   // non‑String key should return null
        assertNull(json.get(null));  // null key should return null
    }
}
