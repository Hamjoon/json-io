package com.cedarsoftware.io;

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

        // JsonValue is abstract, so we need a concrete subclass.
        // JsonObject provides a suitable constructor (Object value, int line, int column).
        try {
            Constructor<? extends JsonValue> ctor =
                    JsonObject.class.getDeclaredConstructor(Object.class, int.class, int.class);
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance("sample", expectedLine, 0);
        } catch (NoSuchMethodException | InstantiationException e) {
            // If the constructor is not available, fall back to the no‑arg constructor
            // and set the private 'line' field reflectively.
            Constructor<? extends JsonValue> defaultCtor =
                    JsonObject.class.getDeclaredConstructor();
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
