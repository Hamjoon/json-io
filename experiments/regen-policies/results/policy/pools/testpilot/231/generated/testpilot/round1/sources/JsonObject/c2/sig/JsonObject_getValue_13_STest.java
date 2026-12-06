package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonObject#getValue()}.
 */
public class JsonObject_getValue_13_STest {

    @Test
    public void testGetValue() throws Exception {
        // 1. Verify that a newly created JsonObject returns null for getValue()
        JsonObject empty = new JsonObject();
        assertNull("A fresh JsonObject should have a null value", empty.getValue());

        // 2. Set a private 'value' field via reflection and verify getValue() returns it.
        JsonObject obj = new JsonObject();

        // The JsonObject implementation stores the wrapped value in a private field named "value".
        // Use reflection to set it to a known object.
        Field valueField = JsonObject.class.getDeclaredField("value");
        valueField.setAccessible(true);
        String expected = "testString";
        valueField.set(obj, expected);

        // Now getValue() should return the same instance we stored.
        Object actual = obj.getValue();
        assertSame("getValue() should return the exact object stored in the private field", expected, actual);
    }
}
