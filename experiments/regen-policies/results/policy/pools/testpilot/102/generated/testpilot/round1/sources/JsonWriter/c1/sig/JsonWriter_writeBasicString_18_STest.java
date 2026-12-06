package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class JsonWriter_writeBasicString_18_STest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Test a string containing characters that must be escaped in JSON
        StringWriter writer = new StringWriter();
        String input = "Hello \"World\"\nTab\tBackslash\\ and \u0001 control";
        JsonWriter.writeBasicString(writer, input);
        String expected = "\"Hello \\\"World\\\"\\nTab\\tBackslash\\\\ and \\u0001 control\"";
        assertEquals(expected, writer.toString());

        // Test an empty string – should produce two quotes with nothing between them
        StringWriter emptyWriter = new StringWriter();
        JsonWriter.writeBasicString(emptyWriter, "");
        assertEquals("\"\"", emptyWriter.toString());
    }
}
