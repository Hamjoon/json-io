package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_get_24_SUTest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with various key/value types
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put(1, "one");
        json.put("nullValue", null);

        JsonObject nested = new JsonObject();
        nested.put("innerKey", "innerValue");
        json.put("nested", nested);

        // Act & Assert: verify retrieval of existing keys
        assertEquals("Alice", json.get("name"));
        assertEquals("one", json.get(1));
        assertSame(nested, json.get("nested"));
        assertEquals("innerValue", ((JsonObject) json.get("nested")).get("innerKey"));

        // Act & Assert: verify behavior for missing keys and null values
        assertNull(json.get("missingKey"));
        assertNull(json.get("nullValue"));
    }
}
