package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeJsonUtf8String(java.io.Writer, String)}.
 */
public class JsonWriter_writeJsonUtf8String_19_STest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input containing characters that must be escaped in JSON strings
        String input = "a\"b\\c\n\t\r\b\f";

        // Expected JSON representation:
        // - surrounding double quotes
        // - double quote escaped as \"
        // - backslash escaped as \\
        // - newline escaped as \n
        // - tab escaped as \t
        // - carriage return escaped as \r
        // - backspace escaped as \b
        // - formfeed escaped as \f
        String expected = "\"a\\\"b\\\\c\\n\\t\\r\\b\\f\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        String actual = writer.toString();

        assertEquals("The JSON string output should match the expected escaped representation",
                     expected, actual);
    }
}
