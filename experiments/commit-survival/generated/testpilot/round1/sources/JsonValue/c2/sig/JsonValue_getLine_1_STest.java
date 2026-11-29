package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link JsonValue#getLine()}.
 */
public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() throws Exception {
        // JsonValue has a package‑private constructor:
        // JsonValue(int line, int column, char[] chars, int start, int end)
        // Use reflection to invoke it with a known line number.
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(
                int.class, int.class, char[].class, int.class, int.class);
        ctor.setAccessible(true);

        int expectedLine = 42;
        int column = 7;
        char[] chars = new char[0];
        int start = 0;
        int end = 0;

        JsonValue jsonValue = ctor.newInstance(expectedLine, column, chars, start, end);

        // Verify that getLine() returns the line supplied to the constructor.
        assertEquals("The line number returned by getLine() should match the constructor argument",
                expectedLine, jsonValue.getLine());
    }
}
