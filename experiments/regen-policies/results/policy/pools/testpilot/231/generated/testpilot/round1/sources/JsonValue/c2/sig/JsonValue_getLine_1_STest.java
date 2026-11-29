package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getLine()}.
 */
public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() throws Exception {
        // Try to instantiate JsonValue using the most common public constructor (Object, int, int)
        JsonValue jsonValue;
        try {
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class, int.class, int.class);
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance("sample", 42, 0);
        } catch (NoSuchMethodException e) {
            // Fallback: use the no‑arg constructor and set the private 'line' field via reflection
            Constructor<JsonValue> defaultCtor = JsonValue.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            jsonValue = defaultCtor.newInstance();

            Field lineField = JsonValue.class.getDeclaredField("line");
            lineField.setAccessible(true);
            lineField.setInt(jsonValue, 42);
        }

        // Verify that getLine() returns the line number we supplied (or set) above.
        assertEquals("The line number returned by getLine() should match the value set in the constructor or field.",
                     42, jsonValue.getLine());

        // Additional sanity check: a different line number should be reported correctly.
        // Re‑use the same instance by modifying the private field directly.
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        lineField.setInt(jsonValue, 7);
        assertEquals("After changing the internal line field, getLine() should reflect the new value.",
                     7, jsonValue.getLine());
    }
}
