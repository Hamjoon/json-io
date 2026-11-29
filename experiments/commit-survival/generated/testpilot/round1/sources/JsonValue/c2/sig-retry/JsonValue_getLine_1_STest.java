package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link JsonValue#getLine()}.
 *
 * The original test failed because the exact constructor signature of {@link JsonValue}
 * changed in newer versions of json‑io.  Instead of hard‑coding the signature we locate
 * a constructor whose first three parameters are {@code int, int, char[]} (the
 * line, column and character buffer) and invoke it with sensible default values for
 * any additional parameters.  This makes the test resilient to future constructor
 * changes while still verifying that {@link JsonValue#getLine()} returns the line
 * number supplied to the constructor.
 */
public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() throws Exception {
        // Find a constructor whose first three parameters are (int, int, char[])
        Constructor<JsonValue> targetCtor = null;
        for (Constructor<?> ctor : JsonValue.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 3 &&
                params[0] == int.class &&
                params[1] == int.class &&
                params[2] == char[].class) {
                @SuppressWarnings("unchecked")
                Constructor<JsonValue> c = (Constructor<JsonValue>) ctor;
                targetCtor = c;
                break;
            }
        }

        assertNotNull("Unable to locate a suitable JsonValue constructor", targetCtor);
        targetCtor.setAccessible(true);

        // Prepare arguments: first three are the ones we control, the rest get default values.
        Class<?>[] paramTypes = targetCtor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];

        int expectedLine = 42;
        int column = 7;
        char[] chars = new char[0];
        int start = 0;
        int end = 0;

        // Populate the first three mandatory arguments.
        args[0] = expectedLine;
        args[1] = column;
        args[2] = chars;

        // Fill any remaining parameters with sensible defaults.
        for (int i = 3; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (p == int.class) {
                // Use start/end for the first two extra int parameters if they exist,
                // otherwise just 0.
                args[i] = (i == 3) ? start : (i == 4) ? end : 0;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == char[].class) {
                args[i] = new char[0];
            } else {
                args[i] = null; // fallback for reference types
            }
        }

        // Instantiate the JsonValue.
        JsonValue jsonValue = targetCtor.newInstance(args);

        // Verify that getLine() returns the line supplied to the constructor.
        assertEquals("The line number returned by getLine() should match the constructor argument",
                expectedLine, jsonValue.getLine());
    }
}
