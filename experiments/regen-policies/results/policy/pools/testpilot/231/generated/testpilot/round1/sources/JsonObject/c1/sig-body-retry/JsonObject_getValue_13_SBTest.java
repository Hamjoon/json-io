package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_13_SBTest {

    @Test
    public void testGetValue() {
        // Create a fresh JsonObject instance (uses the default constructor)
        JsonObject jsonObject = new JsonObject();

        // --------------------------------------------------------------------
        // 1) Verify that a value stored under the "value" key is returned.
        // --------------------------------------------------------------------
        String expected = "myTestValue";
        // JsonObject behaves like a Map, so we can put the entry directly.
        jsonObject.put("value", expected);
        assertEquals("getValue() should return the object stored under the \"value\" key",
                     expected, jsonObject.getValue());

        // --------------------------------------------------------------------
        // 2) Verify that when the \"value\" key is absent, getValue() returns null.
        // --------------------------------------------------------------------
        jsonObject.remove("value");
        assertNull("getValue() should return null when the \"value\" key is not present",
                   jsonObject.getValue());
    }
}
