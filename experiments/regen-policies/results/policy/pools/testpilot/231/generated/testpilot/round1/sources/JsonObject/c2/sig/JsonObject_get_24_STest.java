package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_get_24_STest {

    @Test
    public void testGet() {
        // Arrange – create a JsonObject and populate it with a few entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);
        jsonObject.put("active", true);

        // Act & Assert – retrieve values for existing keys
        assertEquals("Alice", jsonObject.get("name"));
        assertEquals(30, jsonObject.get("age"));
        assertEquals(true, jsonObject.get("active"));

        // Act & Assert – request a key that does not exist; should return null
        assertNull(jsonObject.get("missingKey"));

        // Act & Assert – request with a key of a different type (non‑String);
        // JsonObject#get(Object) follows Map semantics and should return null
        assertNull(jsonObject.get(123));

        // Act & Assert – a CharSequence that equals a stored key should also work
        CharSequence csKey = new StringBuilder("name");
        assertEquals("Alice", jsonObject.get(csKey));
    }
}
