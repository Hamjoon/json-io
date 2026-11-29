package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

/**
 * Tests for {@link JsonWriter#writeJsonUtf8String(java.io.Writer, String)}.
 */
public class JsonWriter_writeJsonUtf8String_19_SBTest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Test a string that contains characters requiring JSON escaping.
        String input = "He said \"Hello\"\nBackslash: \\";
        String expected = "\"He said \\\"Hello\\\"\\nBackslash: \\\\\"";

        StringWriter writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, input);
        assertEquals("Escaped JSON string does not match expected output", expected, writer.toString());

        // Test an empty string – should produce just two quotes.
        writer = new StringWriter();
        JsonWriter.writeJsonUtf8String(writer, "");
        assertEquals("Empty string should be written as \"\"", "\"\"", writer.toString());
    }
}
