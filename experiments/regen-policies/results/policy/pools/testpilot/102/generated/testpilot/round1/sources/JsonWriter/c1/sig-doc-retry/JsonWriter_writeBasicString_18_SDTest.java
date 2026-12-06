package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Arrange
        StringWriter writer = new StringWriter();
        String input = "a\"b\\c\n\r\t"; // contains characters that normally need escaping

        // Act
        JsonWriter.writeBasicString(writer, input);

        // Assert
        // JsonWriter.writeBasicString writes a JSON string literal:
        // it surrounds the value with double‑quotes and escapes characters
        // that must be escaped in JSON (", \, newline, carriage‑return, tab, etc.).
        String expected = "\"a\\\"b\\\\c\\n\\r\\t\"";
        assertEquals("The writer should contain the JSON‑escaped string literal",
                     expected, writer.toString());
    }
}
