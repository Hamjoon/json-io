package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link JsonValue#getLine()}.
 */
public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() {
        final int expectedLine = 57;

        try {
            // Look for the constructor that matches the signature used by JsonValue:
            // (int line, int column, char[] buffer, int start, int end)
            Constructor<?> targetCtor = null;
            for (Constructor<?> c : JsonValue.class.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 5 &&
                    p[0] == int.class && p[1] == int.class &&
                    p[2] == char[].class && p[3] == int.class && p[4] == int.class) {
                    targetCtor = c;
                    break;
                }
            }

            assertNotNull("Expected JsonValue constructor (int,int,char[],int,int) not found", targetCtor);
            targetCtor.setAccessible(true);

            // Build the argument list: line, column, buffer, start, end
            Object[] args = new Object[] {
                    expectedLine,          // line
                    0,                    // column (any int)
                    new char[0],          // buffer (empty)
                    0,                    // start
                    0                     // end
            };

            JsonValue jsonValue = (JsonValue) targetCtor.newInstance(args);

            assertEquals("JsonValue#getLine() should return the line supplied to the constructor",
                         expectedLine, jsonValue.getLine());

        } catch (Exception e) {
            fail("Failed to instantiate JsonValue via reflection: " + e);
        }
    }
}
