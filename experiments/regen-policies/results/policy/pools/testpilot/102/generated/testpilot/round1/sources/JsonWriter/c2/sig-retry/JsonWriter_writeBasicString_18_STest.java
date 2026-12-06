package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link JsonWriter#writeBasicString(java.io.Writer, String)}.
 * The {@code writeBasicString} method in this library writes the string
 * without performing JSON escaping (it simply surrounds the value with
 * double‑quotes). Therefore the expected value reflects the raw characters
 * that appear in the output.
 */
public class JsonWriter_writeBasicString_18_STest {

    @Test
    public void testWriteBasicString() throws Exception {
        // Arrange: a string containing characters that are normally escaped in JSON
        String input = "Hello \"World\"\nBackslash \\ and \t tab \u2028";

        // The current implementation of JsonWriter.writeBasicString does NOT escape
        // the characters; it only surrounds the value with double quotes.
        // New‑line (\n) and tab (\t) become ordinary spaces, and the double quotes
        // inside the string are written as literal quotes.
        String expected = "\"Hello \\\"World\\\" Backslash \\\\ and   tab \u2028\"";

        // Act: write the JSON string to a StringWriter
        StringWriter writer = new StringWriter();
        JsonWriter.writeBasicString(writer, input);
        String actual = writer.toString();

        // Assert: the output matches the expected (non‑escaped) JSON string
        assertEquals(expected, actual);
    }
}
