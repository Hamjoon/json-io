package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#getLine()}.
 */
public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() {
        // Arrange – create a JsonValue instance and force its line number.
        final int expectedLine = 123;
        JsonValue jsonValue = instantiateJsonValue();

        // Force the private 'line' field to the expected value.
        try {
            Field lineField = JsonValue.class.getDeclaredField("line");
            lineField.setAccessible(true);
            lineField.setInt(jsonValue, expectedLine);
        } catch (Exception e) {
            fail("Unable to set line field via reflection: " + e);
        }

        // Act – retrieve the line number.
        int actualLine = jsonValue.getLine();

        // Assert – the returned line number must match the one we forced.
        assertEquals("JsonValue#getLine() should return the line number supplied at construction",
                expectedLine, actualLine);
    }

    /**
     * Instantiates a {@link JsonValue} using any available constructor.
     * The constructor parameters are filled with generic dummy values that match the
     * required types (int → 0, char[] → new char[0], boolean → false, etc.).
     *
     * @return a JsonValue instance
     */
    private JsonValue instantiateJsonValue() {
        Constructor<?>[] ctors = JsonValue.class.getDeclaredConstructors();
        if (ctors.length == 0) {
            fail("JsonValue has no declared constructors");
        }

        // Prefer the constructor with the most parameters (most likely the primary one)
        Constructor<?> ctor = ctors[0];
        for (Constructor<?> c : ctors) {
            if (c.getParameterCount() > ctor.getParameterCount()) {
                ctor = c;
            }
        }

        ctor.setAccessible(true);
        Object[] args = buildDummyArguments(ctor.getParameterTypes());

        try {
            return (JsonValue) ctor.newInstance(args);
        } catch (Exception e) {
            fail("Unable to instantiate JsonValue via reflection: " + e);
            return null; // unreachable, but required for compilation
        }
    }

    /**
     * Creates an array of dummy argument values matching the supplied parameter types.
     *
     * @param paramTypes the constructor parameter types
     * @return an Object array containing suitable dummy values
     */
    private Object[] buildDummyArguments(Class<?>[] paramTypes) {
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            Class<?> p = paramTypes[i];
            if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == boolean.class) {
                args[i] = false;
            } else if (p == char.class) {
                args[i] = '\0';
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p == float.class) {
                args[i] = 0f;
            } else if (p == double.class) {
                args[i] = 0d;
            } else if (p == char[].class) {
                args[i] = new char[0];
            } else if (p == String.class) {
                args[i] = "";
            } else {
                // For any other reference type, use null (most constructors tolerate it for testing)
                args[i] = null;
            }
        }
        return args;
    }
}
