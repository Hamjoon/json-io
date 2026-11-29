package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#writeBasicString(java.io.Writer, String)}.
 */
public class JsonWriter_writeBasicString_18_STest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Define a set of input strings and their expected JSON‑escaped output.
        // The expected output always includes the surrounding double quotes.
        Object[][] cases = new Object[][]{
                // simple string – no escaping needed
                {"abc", "\"abc\""},
                // string containing a double quote and a backslash
                {"He said \"Hello\" \\ Bye", "\"He said \\\"Hello\\\" \\\\ Bye\""},
                // control characters: newline, carriage return, tab, backspace, formfeed
                {"Line1\nLine2\rTab\tBack\bForm\f", "\"Line1\\nLine2\\rTab\\tBack\\bForm\\f\""},
                // characters that must be escaped as Unicode (e.g., 0x00, 0x1F)
                {"\u0000\u001F", "\"\\u0000\\u001F\""},
                // a Unicode character that is not a control character (should be emitted as‑is)
                {"\u20AC", "\"\u20AC\""},
                // a line separator (U+2028) and paragraph separator (U+2029) – must be escaped in JSON
                {"\u2028\u2029", "\"\\u2028\\u2029\""},
                // null input – JsonWriter writes the literal null (without quotes)
                {null, "null"}
        };

        for (Object[] c : cases) {
            String input = (String) c[0];
            String expected = (String) c[1];

            StringWriter writer = new StringWriter();
            JsonWriter.writeBasicString(writer, input);
            String actual = writer.toString();

            assertEquals("Failed for input: " + (input == null ? "null" : input), expected, actual);
        }
    }
}
