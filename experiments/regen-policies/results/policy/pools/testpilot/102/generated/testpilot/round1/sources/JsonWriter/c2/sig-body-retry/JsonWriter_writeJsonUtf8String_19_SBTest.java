package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeJsonUtf8String_19_SBTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // 1. null input should produce the literal "null"
        StringWriter nullWriter = new StringWriter();
        JsonWriter.writeJsonUtf8String(nullWriter, null);
        assertEquals("null", nullWriter.toString());

        // 2. Complex string containing control chars, quotes, backslashes, slash,
        //    DEL (0x7F), a non‑ASCII character and a supplementary Unicode character.
        StringBuilder sb = new StringBuilder();
        sb.append("Hello");          // normal ASCII
        sb.append('\n');             // newline -> \n
        sb.append("World");          // more ASCII
        sb.append('\"');             // double quote -> \"
        sb.append('\\');             // backslash -> \\
        sb.append('/');              // forward slash -> /
        sb.append((char)0x7F);       // DEL control char -> \u007F
        sb.append('é');              // non‑ASCII (U+00E9) -> direct output
        sb.append("\uD83D\uDE00");   // 😀 (U+1F600) supplementary char -> direct output
        String input = sb.toString();

        // Expected JSON string according to the implementation rules
        // Note: the DEL character is escaped as \u007F (uppercase hex letters)
        String expected = "\"Hello\\nWorld\\\"\\\\/\\u007Fé😀\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals(expected, writer.toString());

        // Additional sanity check: the output length matches expectation
        assertThat(writer.toString().length(), Matchers.equalTo(expected.length()));
    }
}
