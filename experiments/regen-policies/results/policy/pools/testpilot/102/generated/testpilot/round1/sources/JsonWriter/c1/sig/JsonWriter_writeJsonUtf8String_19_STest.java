package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.io.StringWriter;
import java.io.IOException;
import static org.junit.Assert.*;

public class JsonWriter_writeJsonUtf8String_19_STest {

    @Test
    public void testWriteJsonUtf8String() throws IOException {
        // Input containing characters that must be escaped in JSON strings
        String input = "He said \"Hi\" and left\\";
        // Writer that captures the output in memory
        StringWriter writer = new StringWriter();

        // Call the method under test
        JsonWriter.writeJsonUtf8String(writer, input);

        // The expected JSON string literal (including surrounding double quotes)
        String expected = "\"He said \\\"Hi\\\" and left\\\\\"";

        // Verify that the writer received exactly the expected JSON string
        assertEquals(expected, writer.toString());
    }
}
