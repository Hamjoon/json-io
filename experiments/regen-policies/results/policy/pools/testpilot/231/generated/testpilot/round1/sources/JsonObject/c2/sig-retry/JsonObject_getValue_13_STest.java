package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_13_STest {

    @Test
    public void testGetValue() {
        // 1. Verify that a newly created JsonObject returns null for getValue()
        JsonObject empty = new JsonObject();
        assertNull("A fresh JsonObject should have a null value", empty.getValue());

        // 2. Create a JsonObject with a known value and verify getValue() returns it.
        String expected = "testString";
        JsonObject obj = new JsonObject(expected);

        // Now getValue() should return the same instance we supplied.
        Object actual = obj.getValue();
        assertSame("getValue() should return the exact object supplied to the constructor", expected, actual);
    }
}
