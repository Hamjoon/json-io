package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class JsonObject_clear_21_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("intKey", 42);
        jsonObject.put("stringKey", "value");
        jsonObject.put("booleanKey", true);

        // Verify the object is populated as expected
        assertEquals("Pre‑condition: size should be 3", 3, jsonObject.size());
        assertFalse("Pre‑condition: object should not be empty", jsonObject.isEmpty());
        assertEquals(Integer.valueOf(42), jsonObject.get("intKey"));
        assertEquals("value", jsonObject.get("stringKey"));
        assertEquals(Boolean.TRUE, jsonObject.get("booleanKey"));

        // Act: clear the JsonObject
        jsonObject.clear();

        // Assert: after clear the JsonObject should be empty and contain no keys
        assertTrue("After clear the object should be empty", jsonObject.isEmpty());
        assertEquals("After clear the size should be 0", 0, jsonObject.size());
        assertNull("After clear, get should return null for previous keys", jsonObject.get("intKey"));
        assertNull("After clear, get should return null for previous keys", jsonObject.get("stringKey"));
        assertNull("After clear, get should return null for previous keys", jsonObject.get("booleanKey"));

        // Act again: clear an already empty JsonObject (should be a no‑op and not throw)
        jsonObject.clear();

        // Assert: still empty and size remains 0
        assertTrue("Clearing an already empty object should keep it empty", jsonObject.isEmpty());
        assertEquals("Size should remain 0 after clearing an empty object", 0, jsonObject.size());
    }
}
