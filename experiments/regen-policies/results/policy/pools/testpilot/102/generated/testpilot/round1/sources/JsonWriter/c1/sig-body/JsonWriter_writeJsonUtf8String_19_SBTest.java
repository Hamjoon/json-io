package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class JsonWriter_writeJsonUtf8String_19_SBTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Test null handling
        StringWriter nullWriter = new StringWriter();
        JsonWriter.writeJsonUtf8String(nullWriter, null);
        assertEquals("null", nullWriter.toString());

        // Build a string containing:
        // - control characters with special escapes (\b, \f, \n, \r, \t)
        // - a generic control character (U+0001) that should be escaped as \u0001
        // - a double‑quote, a backslash and a forward slash
        // - a non‑ASCII BMP character (é)
        // - a supplementary character (😀, U+1F600)
        String input = "\b\f\n\r\t"          // special control chars
                     + "\u0001"             // generic control char
                     + "\"\\/"              // quote, backslash, forward slash
                     + "é"                  // non‑ASCII BMP char
                     + "\uD83D\uDE00";      // supplementary char (😀)

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);

        // Expected JSON string:
        // " \b \f \n \r \t \u0001 \" \\ / é 😀 "
        // with proper escaping and surrounding double quotes.
        String expected = "\"\\b\\f\\n\\r\\t\\u0001\\\"\\\\/é\uD83D\uDE00\"";

        assertEquals(expected, writer.toString());
    }
}
