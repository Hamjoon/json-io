package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_clear_21_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it with some entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("intKey", 42);
        jsonObject.put("stringKey", "value");
        jsonObject.put("boolKey", Boolean.TRUE);

        // Pre‑condition checks: the object should contain the entries we added
        assertEquals("Pre‑condition size should be 3", 3, jsonObject.size());
        assertFalse("Pre‑condition should not be empty", jsonObject.isEmpty());
        assertTrue("Should contain key 'intKey'", jsonObject.containsKey("intKey"));
        assertTrue("Should contain key 'stringKey'", jsonObject.containsKey("stringKey"));
        assertTrue("Should contain key 'boolKey'", jsonObject.containsKey("boolKey"));
        assertEquals("Value for 'intKey' should be 42", 42, jsonObject.get("intKey"));
        assertEquals("Value for 'stringKey' should be 'value'", "value", jsonObject.get("stringKey"));
        assertEquals("Value for 'boolKey' should be true", Boolean.TRUE, jsonObject.get("boolKey"));

        // Act: clear the JsonObject
        jsonObject.clear();

        // Assert: after clear the JsonObject must be empty
        assertEquals("Size after clear should be 0", 0, jsonObject.size());
        assertTrue("JsonObject should be empty after clear", jsonObject.isEmpty());

        // All previously stored keys must be absent
        assertFalse("Key 'intKey' should be absent after clear", jsonObject.containsKey("intKey"));
        assertFalse("Key 'stringKey' should be absent after clear", jsonObject.containsKey("stringKey"));
        assertFalse("Key 'boolKey' should be absent after clear", jsonObject.containsKey("boolKey"));

        // Getting any key should return null
        assertNull("Getting 'intKey' after clear should return null", jsonObject.get("intKey"));
        assertNull("Getting 'stringKey' after clear should return null", jsonObject.get("stringKey"));
        assertNull("Getting 'boolKey' after clear should return null", jsonObject.get("boolKey"));

        // Calling clear again on an already empty JsonObject must not throw and must keep it empty
        jsonObject.clear();
        assertEquals("Size should remain 0 after second clear", 0, jsonObject.size());
        assertTrue("JsonObject should still be empty after second clear", jsonObject.isEmpty());
    }
}
