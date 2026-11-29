package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeJsonUtf8String(java.io.Writer, String)}.
 */
public class JsonWriter_writeJsonUtf8String_19_STest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input contains characters that must be escaped in JSON strings:
        //   double quote, backslash, newline, tab, backspace and a Unicode line separator (U+2028)
        String input = "Hello \"World\"\nTab\tBackspace\bBack\\Slash\u2028";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);

        // Expected JSON string literal (including surrounding double quotes)
        // JsonWriter writes the Unicode line separator (U+2028) as the literal character,
        // not as an escaped \u2028 sequence. Therefore the expected string must contain
        // the actual character.
        String expected = "\"Hello \\\"World\\\"\\nTab\\tBackspace\\bBack\\\\Slash\u2028\"";

        assertEquals("The JSON string output should correctly escape special characters",
                     expected, writer.toString());
    }
}
