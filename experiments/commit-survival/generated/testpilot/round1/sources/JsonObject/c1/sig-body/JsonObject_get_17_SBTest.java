package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_get_17_SBTest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with different key types
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("stringKey", "stringValue");
        jsonObject.put(123, "numericKey");
        jsonObject.put(null, "nullKey");

        // Act & Assert: verify that get returns the correct values for existing keys
        assertEquals("stringValue", jsonObject.get("stringKey"));
        assertEquals("numericKey", jsonObject.get(123));
        assertEquals("nullKey", jsonObject.get(null));

        // Act & Assert: verify that get returns null for a missing key
        assertNull(jsonObject.get("missingKey"));

        // Act & Assert: verify that the returned object is the exact same instance stored
        Object stored = new Object();
        jsonObject.put("objectKey", stored);
        assertSame(stored, jsonObject.get("objectKey"));
    }
}
