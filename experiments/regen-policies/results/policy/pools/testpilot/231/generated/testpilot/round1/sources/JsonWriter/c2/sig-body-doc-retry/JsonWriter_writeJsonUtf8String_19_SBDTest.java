package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeJsonUtf8String_19_SBDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // ----- Test non‑null string with a variety of characters -----
        StringWriter writer = new StringWriter();

        // Build a string containing:
        //   - quotes, backslashes, control characters, DEL (0x7F)
        //   - a forward slash (which should NOT be escaped)
        //   - a BMP Unicode character (é)
        //   - a supplementary Unicode character (😀 U+1F600)
        //   - control characters are escaped with their short forms or \\uXXXX
        String input = "Hello \"World\"\\"
                + "\nTab\tBackspace\bFormFeed\fCarriage\rReturn DEL"
                + ((char) 0x7F)
                + " Slash / Unicode é \uD83D\uDE00";

        JsonWriter.writeJsonUtf8String(writer, input);
        String actual = writer.toString();

        // Expected JSON string:
        //   - control characters are escaped with their short forms or \uXXXX
        //   - double quote and backslash are escaped
        //   - forward slash is left as is
        //   - non‑ASCII characters are emitted directly (UTF‑8)
        String expected = "\"Hello \\\"World\\\"\\\\"
                + "\\nTab\\tBackspace\\bFormFeed\\fCarriage\\rReturn DEL\\u007f"
                + " Slash / Unicode é \uD83D\uDE00\"";

        assertEquals("JSON string with mixed characters should be correctly escaped",
                expected, actual);

        // ----- Test null input -----
        StringWriter nullWriter = new StringWriter();
        JsonWriter.writeJsonUtf8String(nullWriter, null);
        assertEquals("null", nullWriter.toString());
    }
}
