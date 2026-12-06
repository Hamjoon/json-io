package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link JsonValue#getLine()}.
 */
public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() {
        // Arrange – create a JsonValue instance with a known line number.
        final int expectedLine = 123;
        JsonValue jsonValue;
        try {
            // JsonValue does not expose a public no‑arg constructor, so use reflection
            // to invoke the (int line, int column, char[] chars, int start, int end) constructor.
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(
                    int.class, int.class, char[].class, int.class, int.class);
            ctor.setAccessible(true);
            // Use dummy values for the other parameters – they are irrelevant for this test.
            jsonValue = ctor.newInstance(expectedLine, 0, new char[0], 0, 0);
        } catch (Exception e) {
            fail("Unable to instantiate JsonValue via reflection: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // Act – retrieve the line number.
        int actualLine = jsonValue.getLine();

        // Assert – the returned line number must match the one supplied to the constructor.
        assertEquals("JsonValue#getLine() should return the line number supplied at construction",
                expectedLine, actualLine);
    }
}
