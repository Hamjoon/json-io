package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_get_22_STest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);
        jsonObject.put("active", true);

        // Act & Assert: retrieve existing keys
        assertEquals("Alice", jsonObject.get("name"));
        assertEquals(30, jsonObject.get("age"));
        assertEquals(true, jsonObject.get("active"));

        // Act & Assert: missing key returns null
        assertNull(jsonObject.get("missing"));

        // Act & Assert: a different object that is equal to the key string works
        assertEquals("Alice", jsonObject.get(new String("name")));

        // Act & Assert: a non‑String key (even if its toString matches) does not retrieve the value
        assertNull(jsonObject.get(new StringBuilder("name")));
    }
}
