package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

public class JsonWriter_writeBasicString_18_STest {

    @Test
    public void testWriteBasicString() throws Exception {
        // Arrange: a string containing characters that must be escaped in JSON
        String input = "Hello \"World\"\nBackslash \\ and \t tab \u2028";

        // Expected JSON representation (including surrounding double quotes)
        String expected = "\"Hello \\\"World\\\"\\nBackslash \\\\ and \\t tab \\u2028\"";

        // Act: write the JSON string to a StringWriter
        StringWriter writer = new StringWriter();
        JsonWriter.writeBasicString(writer, input);
        String actual = writer.toString();

        // Assert: the output matches the expected escaped JSON string
        assertEquals(expected, actual);
    }
}
