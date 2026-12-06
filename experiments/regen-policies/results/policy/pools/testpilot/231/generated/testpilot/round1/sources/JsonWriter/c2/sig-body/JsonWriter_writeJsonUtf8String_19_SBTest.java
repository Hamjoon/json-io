package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;
import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_SBTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // 1. Null input should produce the literal "null"
        StringWriter nullOut = new StringWriter();
        JsonWriter.writeJsonUtf8String(nullOut, null);
        assertEquals("null", nullOut.toString());

        // 2. Complex string containing all special cases
        StringBuilder sb = new StringBuilder();
        sb.append('\"');               // double quote
        sb.append("Hello");
        sb.append('\n');               // newline
        sb.append("World");
        sb.append('\b');               // backspace
        sb.append('\f');               // formfeed
        sb.append('\r');               // carriage return
        sb.append('\t');               // tab
        sb.append('\\');               // backslash
        sb.append('/');                // forward slash (no escaping)
        sb.append('é');                // non‑ASCII character
        sb.append((char)0x7F);         // DEL control character (must be escaped)
        sb.append("\uD83D\uDE00");     // supplementary character (😀)

        String input = sb.toString();

        // Expected JSON string:
        // Opening quote, escaped double‑quote, Hello, \n, World, \b, \f, \r, \t,
        // escaped backslash, '/', é, \u007f, 😀, closing quote
        String expected = "\"\\\"Hello\\nWorld\\b\\f\\r\\t\\\\/é\\u007f\uD83D\uDE00\"";

        StringWriter out = new StringWriter();
        JsonWriter.writeJsonUtf8String(out, input);
        assertEquals(expected, out.toString());
    }
}
