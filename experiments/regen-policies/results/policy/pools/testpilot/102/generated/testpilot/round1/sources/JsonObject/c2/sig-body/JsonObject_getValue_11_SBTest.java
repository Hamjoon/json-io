package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_getValue_11_SBTest {

    @Test
    public void testGetValue() {
        // Create a fresh JsonObject – it should have no entry for the internal "value" key.
        JsonObject jsonObject = new JsonObject();
        assertNull("When no \"value\" entry exists, getValue() must return null.", jsonObject.getValue());

        // Add a simple value and verify that getValue() returns it.
        jsonObject.put("value", "hello world");
        assertEquals("hello world", jsonObject.getValue());

        // Overwrite the value with a different type (Integer) and verify again.
        jsonObject.put("value", 42);
        assertEquals(42, jsonObject.getValue());

        // Explicitly store a null value – getValue() should now return null.
        jsonObject.put("value", null);
        assertNull("When the \"value\" entry is explicitly null, getValue() must return null.", jsonObject.getValue());
    }
}
