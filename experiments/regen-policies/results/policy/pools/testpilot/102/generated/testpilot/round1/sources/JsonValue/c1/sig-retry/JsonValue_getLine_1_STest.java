package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link JsonValue#getLine()}.
 *
 * The {@code JsonValue} class may have different constructor signatures across
 * library versions (e.g. an extra {@code boolean} flag). This test locates a
 * constructor whose first three parameters are {@code int, int, char} and
 * supplies default values for any additional parameters, ensuring the test
 * works with all supported versions.
 */
public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() throws Exception {
        // Locate a constructor whose first three parameters are (int line, int column, char type)
        Constructor<JsonValue> ctor = null;
        for (Constructor<?> c : JsonValue.class.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length >= 3 &&
                p[0] == int.class && p[1] == int.class && p[2] == char.class) {
                @SuppressWarnings("unchecked")
                Constructor<JsonValue> tmp = (Constructor<JsonValue>) c;
                ctor = tmp;
                break;
            }
        }
        assertNotNull("Expected a JsonValue constructor with signature (int line, int column, char type, ...)", ctor);
        ctor.setAccessible(true);

        int expectedLine = 42;
        int column = 7;
        char type = '{';
        Object value = null; // typical value for the fourth parameter (may be ignored)

        // Build argument list matching the discovered constructor
        Class<?>[] paramTypes = ctor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        args[0] = expectedLine;
        args[1] = column;
        args[2] = type;

        // Fill any remaining parameters with sensible defaults
        for (int i = 3; i < paramTypes.length; i++) {
            Class<?> pt = paramTypes[i];
            if (pt == boolean.class) {
                args[i] = false;
            } else if (pt == byte.class) {
                args[i] = (byte) 0;
            } else if (pt == short.class) {
                args[i] = (short) 0;
            } else if (pt == int.class) {
                args[i] = 0;
            } else if (pt == long.class) {
                args[i] = 0L;
            } else if (pt == float.class) {
                args[i] = 0.0f;
            } else if (pt == double.class) {
                args[i] = 0.0d;
            } else if (pt == char.class) {
                args[i] = '\0';
            } else {
                // For reference types, use null (or the provided value for the 4th slot if it matches)
                args[i] = (i == 3 && pt.isInstance(value)) ? value : null;
            }
        }

        // Create the JsonValue instance
        JsonValue jsonValue = ctor.newInstance(args);

        // Verify that getLine() returns the line we supplied
        assertEquals("JsonValue#getLine() should return the line supplied to the constructor",
                     expectedLine, jsonValue.getLine());
    }
}
