package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_get_22_SUTest {

    @Test
    public void testGet() {
        // Create a JsonObject and populate it with simple entries
        JsonObject root = new JsonObject();
        root.put("name", "Alice");
        root.put("age", 30);

        // Verify that get returns the correct values for existing keys
        assertEquals("Alice", root.get("name"));
        assertEquals(30, root.get("age"));

        // Verify that get returns null for a missing key
        assertNull(root.get("missingKey"));

        // Verify that get works with a non‑String key (should also return null)
        assertNull(root.get(123));

        // Add a nested JsonObject and test retrieval through get
        JsonObject address = new JsonObject();
        address.put("city", "Paris");
        address.put("zip", "75001");
        root.put("address", address);

        // Retrieve the nested object and its fields
        Object addressObj = root.get("address");
        assertTrue(addressObj instanceof JsonObject);
        JsonObject retrievedAddress = (JsonObject) addressObj;
        assertEquals("Paris", retrievedAddress.get("city"));
        assertEquals("75001", retrievedAddress.get("zip"));
    }
}
