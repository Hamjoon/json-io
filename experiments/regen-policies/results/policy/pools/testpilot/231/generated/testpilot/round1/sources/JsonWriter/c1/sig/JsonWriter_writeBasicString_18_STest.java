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
        // Expected JSON string literal (including surrounding quotes)
        String expected = "\"He said, \\\"Hello\\\\World\\\"\\nNew line\\tTab\\u0001\"";
        assertEquals("Escaped JSON string does not match expected output", expected, writer.toString());

        // Test handling of a null value – should write the literal null (no quotes)
        writer = new StringWriter();
        JsonWriter.writeBasicString(writer, null);
        assertEquals("Null input should be written as the literal null", "null", writer.toString());
    }
}
