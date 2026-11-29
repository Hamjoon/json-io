package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;
import java.io.IOException;

import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_SDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input containing control characters, quotes, backslashes and a Unicode character
        String input = "Line1\nLine2\t\"Quote\"\\Backspace\b\f\r\u263A";

        // Expected JSON string (including surrounding quotes) with proper escaping
        String expected = "\"Line1\\nLine2\\t\\\"Quote\\\"\\\\Backspace\\b\\f\\r\\u263A\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        String actual = writer.toString();

        assertEquals("The JSON string output should be correctly escaped", expected, actual);
    }
}
