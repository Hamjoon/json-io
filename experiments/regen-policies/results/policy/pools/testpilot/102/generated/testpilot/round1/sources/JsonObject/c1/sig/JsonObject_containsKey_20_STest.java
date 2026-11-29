package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsKey_20_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a JsonObject and populate it with known keys
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);
        json.put("active", true);

        // Act & Assert: verify that existing keys are reported as present
        assertTrue("JsonObject should contain key 'name'", json.containsKey("name"));
        assertTrue("JsonObject should contain key 'age'", json.containsKey("age"));
        assertTrue("JsonObject should contain key 'active'", json.containsKey("active"));

        // Act & Assert: verify that a missing key is reported as absent
        assertFalse("JsonObject should not contain key 'missing'", json.containsKey("missing"));

        // Act & Assert: verify that containsKey works with a null argument (should be false)
        assertFalse("JsonObject should not contain a null key", json.containsKey(null));

        // Act & Assert: verify that containsKey is type‑agnostic – a key of a different type is not found
        assertFalse("JsonObject should not treat a value as a key", json.containsKey(30));
    }
}
