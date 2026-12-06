// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Test class for {@link JsonValue#getLine()}.
 * The test creates a {@code JsonValue} instance via its no‑arg constructor,
 * sets the internal {@code line} field via reflection, and verifies that
 * {@code getLine()} returns the expected value.
 */
public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() throws Exception {
        // The line number we expect to retrieve
        final int expectedLine = 123;

        // JsonValue has a no‑arg constructor (package‑private). Use it.
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance();

        // Locate the private 'line' field and set it to the expected value.
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(jsonValue, expectedLine);

        // Verify that getLine() returns the line we supplied.
        assertEquals("JsonValue#getLine() should return the line supplied via reflection",
                     expectedLine, jsonValue.getLine());
    }
}
