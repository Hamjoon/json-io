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
        // JsonValue has a constructor (int line, int column, char type, Object value)
        // Use reflection to locate it – the exact signature may vary between versions,
        // but the first int argument is the line number we want to verify.
        Constructor<JsonValue> ctor = null;
        for (Constructor<?> c : JsonValue.class.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 4 &&
                p[0] == int.class && p[1] == int.class &&
                p[2] == char.class) {
                // found the expected constructor
                @SuppressWarnings("unchecked")
                Constructor<JsonValue> tmp = (Constructor<JsonValue>) c;
                ctor = tmp;
                break;
            }
        }
        assertNotNull("Expected JsonValue(int line, int column, char type, Object value) constructor", ctor);
        ctor.setAccessible(true);

        int expectedLine = 42;
        int column = 7;
        char type = '{';
        Object value = null;

        JsonValue jsonValue = ctor.newInstance(expectedLine, column, type, value);

        // Verify that getLine() returns the line we passed to the constructor.
        assertEquals("JsonValue#getLine() should return the line supplied to the constructor",
                     expectedLine, jsonValue.getLine());
    }
}
