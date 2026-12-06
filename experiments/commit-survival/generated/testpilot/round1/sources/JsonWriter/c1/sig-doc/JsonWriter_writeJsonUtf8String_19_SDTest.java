package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class JsonWriter_writeJsonUtf8String_19_SDTest {

    @Test
    public void testWriteJsonUtf8String() throws Exception {
        // Build a string containing all special cases:
        //   backspace, formfeed, tab, newline, carriage‑return,
        //   backslash, double‑quote, a control character (0x01),
        //   a space, a tilde, a Latin‑1 character (é) and an emoji (😀).
        String testString = "\b\f\t\n\r\\\"" + (char) 1 + " ~\u00E9\uD83D\uDE00";

        // Expected JSON representation:
        //   surrounding double quotes,
        //   escaped control characters,
        //   escaped backslash and quote,
        //   \u0001 for the control character,
        //   space and tilde unchanged,
        //   é and 😀 emitted as UTF‑8 characters (i.e. as themselves).
        String expected = "\"\\b\\f\\t\\n\\r\\\\\\\"\\u0001 ~\u00E9\uD83D\uDE00\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, testString);
        String actual = writer.toString();

        assertEquals("JsonWriter.writeJsonUtf8String should correctly escape and emit characters",
                     expected, actual);
    }
}
