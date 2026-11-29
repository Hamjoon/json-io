package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_get_17_SBTest {

    @Test
    public void testGet() {
        // Arrange: create a JsonObject and populate it with a few entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("stringKey", "stringValue");
        jsonObject.put(123, "numericKeyValue");
        jsonObject.put(null, "nullKeyValue"); // JsonObject allows null keys like a regular Map

        // Act & Assert: verify that get returns the correct values for existing keys
        assertEquals("stringValue", jsonObject.get("stringKey"));
        assertEquals("numericKeyValue", jsonObject.get(123));
        assertEquals("nullKeyValue", jsonObject.get(null));

        // Act & Assert: verify that get returns null for a missing key
        assertNull(jsonObject.get("missingKey"));
    }
}
