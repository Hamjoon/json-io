package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getLine()} method.
 */
public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() throws Exception {
        // Create an instance of JsonValue using the no‑arg constructor (may be private)
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance();

        // Force the internal line field to a known value
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        int expectedLine = 42;
        lineField.setInt(jsonValue, expectedLine);

        // Verify that getLine() returns the value we set
        assertEquals("JsonValue#getLine() should return the line number set via reflection",
                     expectedLine, jsonValue.getLine());
    }
}
