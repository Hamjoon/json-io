package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#writeJsonUtf8String(java.io.Writer, String)}.
 */
public class JsonWriter_writeJsonUtf8String_19_STest {

    @Test
    public void testWriteJsonUtf8String() throws Exception {
        // Input contains characters that must be escaped in JSON as well as a Unicode character
        // that should be emitted unchanged (UTF‑8) and a line‑separator that must be escaped.
        String input = "a\"b\\c\né\u2028";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        String result = writer.toString();

        // Expected JSON string literal:
        // - surrounding double quotes
        // - \" for the embedded double‑quote
        // - \\ for the backslash
        // - \n for the newline
        // - é is emitted directly (UTF‑8)
        // - the line separator (U+2028) is emitted directly (JsonWriter does not escape it)
        String expected = "\"a\\\"b\\\\c\\né\u2028\"";

        assertEquals("JsonWriter should correctly escape special characters and handle UTF‑8 output",
                     expected, result);
    }
}
