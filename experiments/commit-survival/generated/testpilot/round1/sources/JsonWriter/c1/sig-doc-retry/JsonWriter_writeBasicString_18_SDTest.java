package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#writeBasicString(java.io.Writer, String)}.
 *
 * The {@code writeBasicString} method writes a JSON string literal, i.e. it surrounds the
 * supplied text with double‑quotes and escapes characters that need escaping in JSON.
 */
public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws Exception {
        // Normal alphanumeric string – should be quoted.
        StringWriter writer1 = new StringWriter();
        String input1 = "SimpleString123";
        JsonWriter.writeBasicString(writer1, input1);
        assertEquals("The writer should contain the JSON quoted string",
                "\"SimpleString123\"",
                writer1.toString());

        // Empty string – should become an empty JSON string literal.
        StringWriter writer2 = new StringWriter();
        String input2 = "";
        JsonWriter.writeBasicString(writer2, input2);
        assertEquals("Empty input should result in an empty JSON string literal",
                "\"\"",
                writer2.toString());

        // String containing characters that must be escaped in JSON.
        StringWriter writer3 = new StringWriter();
        String input3 = "Quote:\" Backslash:\\ NewLine:\n Tab:\t";
        JsonWriter.writeBasicString(writer3, input3);
        // Expected JSON representation:
        // "Quote:\" Backslash:\\ NewLine:\n Tab:\t"
        String expected3 = "\"Quote:\\\" Backslash:\\\\ NewLine:\\n Tab:\\t\"";
        assertEquals("Special characters should be escaped according to JSON rules",
                expected3,
                writer3.toString());
    }
}
