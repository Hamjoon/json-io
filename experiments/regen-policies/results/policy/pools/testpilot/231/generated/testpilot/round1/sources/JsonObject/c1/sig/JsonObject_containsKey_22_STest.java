package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_containsKey_22_STest {

    @Test
    public void testContainsKey() {
        // Arrange: create a JsonObject and populate it with a variety of keys
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("stringKey", 123);
        jsonObject.put(99, "numericKey");
        jsonObject.put(Boolean.TRUE, "booleanKey");

        // Act & Assert: verify that containsKey returns true for existing keys
        assertTrue("Should contain key \"stringKey\"", jsonObject.containsKey("stringKey"));
        assertTrue("Should contain key 99", jsonObject.containsKey(99));
        assertTrue("Should contain key Boolean.TRUE", jsonObject.containsKey(Boolean.TRUE));

        // Act & Assert: verify that containsKey returns false for keys that were never added
        assertFalse("Should not contain key \"missingKey\"", jsonObject.containsKey("missingKey"));
        assertFalse("Should not contain key 0", jsonObject.containsKey(0));
        assertFalse("Should not contain key Boolean.FALSE", jsonObject.containsKey(Boolean.FALSE));

        // Additional check: a different but equal String instance should be recognized
        String equalStringKey = new String("stringKey");
        assertTrue("Should recognize equal String instance as existing key", jsonObject.containsKey(equalStringKey));
    }
}
