package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_clear_19_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("intKey", 42);
        jsonObject.put("stringKey", "value");
        jsonObject.put("boolKey", true);

        // Pre‑condition checks
        assertEquals("Object should contain three entries before clear", 3, jsonObject.size());
        assertFalse("Object should not be empty before clear", jsonObject.isEmpty());
        assertEquals(Integer.valueOf(42), jsonObject.get("intKey"));
        assertEquals("value", jsonObject.get("stringKey"));
        assertEquals(Boolean.TRUE, jsonObject.get("boolKey"));

        // Act: clear the object
        jsonObject.clear();

        // Assert: object is now empty and all look‑ups return null
        assertTrue("Object should be empty after clear", jsonObject.isEmpty());
        assertEquals("Size should be zero after clear", 0, jsonObject.size());
        assertNull("Lookup after clear should return null for intKey", jsonObject.get("intKey"));
        assertNull("Lookup after clear should return null for stringKey", jsonObject.get("stringKey"));
        assertNull("Lookup after clear should return null for boolKey", jsonObject.get("boolKey"));

        // Additional sanity: calling clear again on an already empty object should not throw
        jsonObject.clear();
        assertTrue("Object should remain empty after second clear", jsonObject.isEmpty());
        assertEquals("Size should remain zero after second clear", 0, jsonObject.size());
    }
}
