package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#writeBasicString(java.io.Writer, String)}.
 */
public class JsonWriter_writeBasicString_18_SDTest {

    @Test
    public void testWriteBasicString() throws IOException {
        // Arrange: a simple string that contains no characters requiring escaping
        String input = "SimpleString123_ABC-xyz";

        // Act: write the string using the method under test
        StringWriter writer = new StringWriter();
        JsonWriter.writeBasicString(writer, input);
        String output = writer.toString();

        // Assert: the output must be the JSON representation of the string,
        // i.e. the original string surrounded by double‑quotes.
        String expected = "\"" + input + "\"";
        assertEquals("The writer should contain the JSON quoted string that was supplied", expected, output);
    }
}
