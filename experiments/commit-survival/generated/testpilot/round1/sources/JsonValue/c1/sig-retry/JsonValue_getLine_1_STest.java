package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getLine()} method.
 */
public class JsonValue_getLine_1_STest {

    @Test
    public void testGetLine() throws Exception {
        // Use a concrete subclass of JsonValue – JsonObject has a public no‑arg constructor.
        JsonObject jsonValue = new JsonObject();

        // Force the internal line field to a known value via reflection.
        Field lineField = JsonValue.class.getDeclaredField("line");
        lineField.setAccessible(true);
        int expectedLine = 42;
        lineField.setInt(jsonValue, expectedLine);

        // Verify that getLine() returns the value we set.
        assertEquals("JsonValue#getLine() should return the line number set via reflection",
                     expectedLine, jsonValue.getLine());
    }
}
