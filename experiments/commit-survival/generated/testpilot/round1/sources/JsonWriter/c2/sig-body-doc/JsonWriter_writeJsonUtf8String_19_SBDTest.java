package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_SBDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input containing all special JSON escape sequences, a control character, and
        // characters that should be emitted as UTF‑8 (© and 😀).
        String input = "abc\b\f\t\n\r\"\\\u0001\u00A9\uD83D\uDE00";

        // Expected JSON string:
        // - surrounding double quotes
        // - escaped control characters (\b, \f, \t, \n, \r)
        // - escaped quote (\") and backslash (\\)
        // - escaped control char \u0001
        // - © and 😀 emitted directly (UTF‑8)
        String expected = "\"abc\\b\\f\\t\\n\\r\\\"\\\\\\u0001©😀\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        String actual = writer.toString();

        assertEquals("The JSON string output does not match the expected escaped form.", expected, actual);
    }
}
