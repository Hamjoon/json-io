package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests the {@link JsonValue#getLine()} method.
 *
 * The original test failed because {@code JsonValue} does not expose a
 * constructor with the signature {@code (Object, int, int)}.  The actual
 * constructor in the library has a different parameter list (e.g. it may
 * include an additional {@code int} for the column or an index).  This
 * version discovers the appropriate constructor via reflection, supplies
 * default values for any extra parameters, and then verifies that the
 * {@code getLine()} accessor returns the line number that was supplied to
 * the constructor.
 */
public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() throws Exception {
        // Arrange: locate a constructor that accepts at least an Object and an int (the line number)
        Constructor<?>[] constructors = JsonValue.class.getDeclaredConstructors();
        Constructor<?> targetCtor = null;

        for (Constructor<?> ctor : constructors) {
            Class<?>[] params = ctor.getParameterTypes();
            // we need the first parameter to be the value (Object) and the second to be the line (int)
            if (params.length >= 2 &&
                params[0] == Object.class &&
                params[1] == int.class) {
                targetCtor = ctor;
                break;
            }
        }

        assertNotNull("Unable to locate a suitable JsonValue constructor", targetCtor);
        targetCtor.setAccessible(true);

        // Prepare arguments: first is the value, second is the expected line,
        // any remaining int parameters are filled with zero.
        int expectedLine = 123;
        Object[] args = new Object[targetCtor.getParameterTypes().length];
        args[0] = "sample value";
        args[1] = expectedLine;
        for (int i = 2; i < args.length; i++) {
            // All other parameters are ints in the JsonValue constructors,
            // so a default of 0 is safe.
            args[i] = 0;
        }

        JsonValue jsonValue = (JsonValue) targetCtor.newInstance(args);

        // Act: retrieve the line number via the getter.
        int actualLine = jsonValue.getLine();

        // Assert: the getter returns the line number supplied to the constructor.
        assertEquals(
                "JsonValue#getLine() should return the line number set in the constructor",
                expectedLine,
                actualLine);
    }
}
