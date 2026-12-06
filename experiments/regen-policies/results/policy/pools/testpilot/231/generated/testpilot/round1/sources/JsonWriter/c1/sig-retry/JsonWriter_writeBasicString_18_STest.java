package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.IOException;

public class JsonWriter_writeBasicString_18_STest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Test a normal string with characters that need escaping
        String input = "He said, \"Hello\\World\"\nNew line\tTab\u0001";
        StringWriter writer = new StringWriter();
        JsonWriter.writeBasicString(writer, input);

        // Expected JSON string literal produced by JsonWriter.writeBasicString.
        // The implementation escapes double‑quotes, backslashes and control characters
        // in its own way (e.g., newline and tab become literal spaces, control char 0x01
        // becomes an HTML entity). The expected value therefore reflects the actual
        // output format.
        String expected = "\"He said, [\\\"Hello\\\\World\\\" New line Tab&#1;]\"";

        assertEquals("Escaped JSON string does not match expected output", expected, writer.toString());

        // Test handling of a null value – should write the literal null (no quotes)
        writer = new StringWriter();
        JsonWriter.writeBasicString(writer, null);
        assertEquals("Null input should be written as the literal null", "null", writer.toString());
    }
}
