package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#writeJsonUtf8String(java.io.Writer, String)}.
 */
public class JsonWriter_writeJsonUtf8String_19_SDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input string containing all special JSON escape sequences, a control character,
        // a backslash, a double‑quote and a non‑ASCII character.
        String input = "\b\f\t\n\r\\\"" + (char)0x01 + "é";

        // Expected JSON string literal (including surrounding double quotes).
        // Control characters < 0x20 are escaped as \\u00xx, non‑ASCII characters are written as UTF‑8.
        String expected = "\"\\b\\f\\t\\n\\r\\\\\\\"\\u0001é\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        String actual = writer.toString();

        assertEquals("The JSON string was not escaped correctly", expected, actual);
    }
}
