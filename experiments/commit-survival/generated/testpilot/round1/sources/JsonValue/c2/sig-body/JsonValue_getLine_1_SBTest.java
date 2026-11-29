package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getLine()}.
 */
public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() throws Exception {
        final int expectedLine = 123;

        JsonValue jsonValue;

        // Try to use a public (or package‑private) constructor that supplies the line number.
        // The JsonValue class in json‑io normally has a constructor (Object value, int line, int column).
        // If such a constructor is not present, fall back to reflection on the default constructor
        // and set the private 'line' field directly.
        try {
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class, int.class, int.class);
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance("sample", expectedLine, 0);
        } catch (NoSuchMethodException nsme) {
            // No suitable constructor – create an instance via the no‑arg constructor (if it exists)
            // and inject the line value reflectively.
            Constructor<JsonValue> defaultCtor = JsonValue.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            jsonValue = defaultCtor.newInstance();

            Field lineField = JsonValue.class.getDeclaredField("line");
            lineField.setAccessible(true);
            lineField.setInt(jsonValue, expectedLine);
        }

        // Verify that getLine() returns the line we supplied.
        assertEquals("JsonValue#getLine() should return the line number set at construction",
                     expectedLine, jsonValue.getLine());
    }
}
