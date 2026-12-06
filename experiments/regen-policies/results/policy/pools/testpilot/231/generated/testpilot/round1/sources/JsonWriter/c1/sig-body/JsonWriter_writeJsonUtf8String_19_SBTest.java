package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeJsonUtf8String_19_SBTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // 1. Test null handling
        StringWriter nullWriter = new StringWriter();
        JsonWriter.writeJsonUtf8String(nullWriter, null);
        assertEquals("null", nullWriter.toString());

        // 2. Test a string containing all special cases
        //    - control characters (\n, \u001F, \u007F)
        //    - double quote, backslash, forward slash
        //    - non‑ASCII BMP character (©)
        //    - supplementary character (U+1D11E, MUSICAL SYMBOL G CLEF)
        String testString = "Hello\nWorld\"\\/\u001F\u007F\u00A9\uD834\uDD1E";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, testString);
        String result = writer.toString();

        // Build the expected JSON string step‑by‑step for clarity
        StringBuilder expected = new StringBuilder();
        expected.append('\"');                     // opening quote
        expected.append("Hello");                  // normal chars
        expected.append("\\n");                    // newline escaped
        expected.append("World");                  // normal chars
        expected.append("\\\"");                   // escaped double quote
        expected.append("\\\\");                   // escaped backslash
        expected.append('/');                      // forward slash (not escaped)
        expected.append("\\u001f");                // control char U+001F
        expected.append("\\u007f");                // control char U+007F (DEL)
        expected.append('©');                      // © written directly
        expected.append("\uD834\uDD1E");            // supplementary character written directly
        expected.append('\"');                     // closing quote

        assertEquals(expected.toString(), result);
    }
}
