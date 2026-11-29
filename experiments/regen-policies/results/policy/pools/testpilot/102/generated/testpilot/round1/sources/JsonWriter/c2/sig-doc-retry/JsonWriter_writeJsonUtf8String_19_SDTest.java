package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeJsonUtf8String(java.io.Writer, String)}.
 */
public class JsonWriter_writeJsonUtf8String_19_SDTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input containing characters that must be escaped according to JSON spec
        String input = "Hello \"world\"\nTab\tBackslash\\ and Unicode \u2028 and emoji \uD83D\uDE00";

        // Expected JSON string (including surrounding double quotes)
        // JsonWriter does not escape U+2028, so the expected value contains the actual character.
        String expected = "\"Hello \\\"world\\\"\\nTab\\tBackslash\\\\ and Unicode \u2028 and emoji \uD83D\uDE00\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        String actual = writer.toString();

        assertEquals("The JSON string output should be correctly escaped", expected, actual);
    }
}
