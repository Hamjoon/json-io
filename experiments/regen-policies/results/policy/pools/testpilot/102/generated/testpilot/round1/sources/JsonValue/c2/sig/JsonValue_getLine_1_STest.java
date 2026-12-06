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
    public void testGetLine() {
        // The line number we expect to be returned.
        final int expectedLine = 57;

        try {
            // Find a constructor of JsonValue that can be used for instantiation.
            // JsonValue does not have a public no‑arg constructor, so we use reflection.
            Constructor<?>[] constructors = JsonValue.class.getDeclaredConstructors();
            assertTrue("JsonValue should have at least one constructor", constructors.length > 0);

            Constructor<?> ctor = constructors[0];
            ctor.setAccessible(true);

            // Build argument list for the chosen constructor.
            // We fill any int parameters with 0 (except the first int which we set to expectedLine)
            // and any char[] parameters with an empty array.
            Class<?>[] paramTypes = ctor.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            boolean lineSet = false;
            for (int i = 0; i < paramTypes.length; i++) {
                if (paramTypes[i] == int.class) {
                    // Use expectedLine for the first int we encounter, otherwise 0.
                    args[i] = lineSet ? 0 : expectedLine;
                    lineSet = true;
                } else if (paramTypes[i] == char[].class) {
                    args[i] = new char[0];
                } else {
                    // Fallback for any other primitive types (e.g., long, short, etc.)
                    args[i] = 0;
                }
            }

            // Instantiate the JsonValue.
            JsonValue jsonValue = (JsonValue) ctor.newInstance(args);

            // Verify that getLine() returns the line we supplied.
            assertEquals("JsonValue#getLine() should return the line supplied to the constructor",
                         expectedLine, jsonValue.getLine());

        } catch (Exception e) {
            // Any reflection problem should cause the test to fail.
            fail("Failed to instantiate JsonValue via reflection: " + e);
        }
    }
}
