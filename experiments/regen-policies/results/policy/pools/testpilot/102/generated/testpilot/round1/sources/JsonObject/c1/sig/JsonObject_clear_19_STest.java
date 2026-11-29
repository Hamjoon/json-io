package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_clear_19_STest {

    @Test
    public void testClear() {
        // Arrange: create a JsonObject and populate it with several entries
        JsonObject jo = new JsonObject();
        jo.put("int", 42);
        jo.put("string", "hello");
        jo.put("bool", Boolean.TRUE);

        // Pre‑condition checks
        assertEquals("Object should contain three entries before clear", 3, jo.size());
        assertFalse("Object should not be empty before clear", jo.isEmpty());
        assertNotNull("Key 'int' should be present", jo.get("int"));
        assertNotNull("Key 'string' should be present", jo.get("string"));
        assertNotNull("Key 'bool' should be present", jo.get("bool"));

        // Act: clear the JsonObject
        jo.clear();

        // Assert: the object is now empty
        assertEquals("Object should contain zero entries after clear", 0, jo.size());
        assertTrue("Object should be empty after clear", jo.isEmpty());
        assertNull("Key 'int' should no longer be present", jo.get("int"));
        assertNull("Key 'string' should no longer be present", jo.get("string"));
        assertNull("Key 'bool' should no longer be present", jo.get("bool"));
        assertTrue("keySet should be empty after clear", jo.keySet().isEmpty());

        // Act again: clear an already empty JsonObject (should be a no‑op and not throw)
        jo.clear();

        // Final assertions: still empty
        assertEquals("Object should remain empty after second clear", 0, jo.size());
        assertTrue("Object should still be empty after second clear", jo.isEmpty());
    }
}
