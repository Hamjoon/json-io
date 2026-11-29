// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Array;

/**
 * Test class for {@link JsonValue#getLine()}.
 * The test creates a {@code JsonValue} instance via reflection,
 * supplies a known line number to the constructor (or defaults),
 * and verifies that {@code getLine()} returns the expected value.
 */
public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() throws Exception {
        // The line number we expect to retrieve
        final int expectedLine = 123;

        // Locate a constructor that has at least one int parameter (the line field)
        Constructor<?>[] constructors = JsonValue.class.getDeclaredConstructors();
        Constructor<?> targetCtor = null;
        for (Constructor<?> c : constructors) {
            for (Class<?> p : c.getParameterTypes()) {
                if (p == int.class) {
                    targetCtor = c;
                    break;
                }
            }
            if (targetCtor != null) {
                break;
            }
        }
        assertNotNull("Unable to locate a suitable JsonValue constructor", targetCtor);
        targetCtor.setAccessible(true);

        // Build argument list for the constructor:
        // - Use the expected line number for the first int parameter we encounter.
        // - Supply sensible defaults for all other parameters.
        Class<?>[] paramTypes = targetCtor.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        boolean lineAssigned = false;

        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (!lineAssigned && p == int.class) {
                args[i] = expectedLine;          // the line we want to test
                lineAssigned = true;
            } else if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == char.class) {
                args[i] = '\0';
            } else if (p == double.class) {
                args[i] = 0.0;
            } else if (p == float.class) {
                args[i] = 0.0f;
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p.isArray()) {
                // Create an empty array of the required component type
                args[i] = Array.newInstance(p.getComponentType(), 0);
            } else {
                args[i] = null; // for any reference type
            }
        }

        // Instantiate the JsonValue object
        JsonValue jsonValue = (JsonValue) targetCtor.newInstance(args);

        // Verify that getLine() returns the line we supplied
        assertEquals("JsonValue#getLine() should return the line supplied to the constructor",
                     expectedLine, jsonValue.getLine());
    }
}
