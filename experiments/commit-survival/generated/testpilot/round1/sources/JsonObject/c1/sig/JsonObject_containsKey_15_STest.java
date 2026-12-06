package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsKey_15_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a JsonObject and populate it with different key types
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("stringKey", 123);
        jsonObject.put(42, "answer");
        jsonObject.put(true, false);

        // Act & Assert: verify that containsKey returns true for existing keys
        assertTrue("Should contain key \"stringKey\"", jsonObject.containsKey("stringKey"));
        assertTrue("Should contain key 42", jsonObject.containsKey(42));
        assertTrue("Should contain key true", jsonObject.containsKey(true));

        // Act & Assert: verify that containsKey returns false for absent keys
        assertFalse("Should not contain key \"missingKey\"", jsonObject.containsKey("missingKey"));
        assertFalse("Should not contain key 0", jsonObject.containsKey(0));
        assertFalse("Should not contain key null", jsonObject.containsKey(null));

        // Remove a key and ensure containsKey reflects the change
        jsonObject.remove(42);
        assertFalse("After removal, should not contain key 42", jsonObject.containsKey(42));
    }
}
