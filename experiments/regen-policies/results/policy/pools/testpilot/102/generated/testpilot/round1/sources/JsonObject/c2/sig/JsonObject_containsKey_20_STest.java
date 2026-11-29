package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsKey_20_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a JsonObject and populate it with a few entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Cedar");
        jsonObject.put("age", 42);
        jsonObject.put("active", true);

        // Act & Assert: verify that existing keys are reported as present
        assertTrue("Key 'name' should be present", jsonObject.containsKey("name"));
        assertTrue("Key 'age' should be present", jsonObject.containsKey("age"));
        assertTrue("Key 'active' should be present", jsonObject.containsKey("active"));

        // Act & Assert: verify that a non‑existent key is reported as absent
        assertFalse("Key 'missing' should not be present", jsonObject.containsKey("missing"));

        // Act & Assert: verify that null is not considered a valid key (JsonObject behaves like a Map)
        assertFalse("Null key should not be present", jsonObject.containsKey(null));

        // Act & Assert: verify that a key of a different type (e.g., Integer) is not found
        assertFalse("Integer key should not be present", jsonObject.containsKey(123));
    }
}
