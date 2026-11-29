package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getLine()}.
 */
public class JsonValue_getLine_1_STest {

    /**
     * Minimal concrete implementation of {@link JsonValue} so that we can
     * instantiate it for testing.  The constructor simply forwards the
     * arguments to the protected superclass constructor.
     */
    private static class TestJsonValue extends JsonValue {
        TestJsonValue(Object value, int line, int column) {
            super(value, line, column);
        }
    }

    @Test
    public void testGetLine() throws Exception {
        // Create a concrete JsonValue instance with a known line number.
        JsonValue jsonValue = new TestJsonValue("sample", 42, 0);

        // Verify that getLine() returns the line number supplied to the constructor.
        assertEquals("The line number returned by getLine() should match the value set in the constructor.",
                     42, jsonValue.getLine());

        // Change the internal 'line' field via reflection and verify that getLine()
        // reflects the new value.
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(jsonValue, 7);

        assertEquals("After changing the internal line field, getLine() should reflect the new value.",
                     7, jsonValue.getLine());
    }
}
