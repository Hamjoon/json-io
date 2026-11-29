package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture output from JsonWriter
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(outputStream);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the output should consist of a single line separator (no indentation)
        String expected = System.lineSeparator(); // JsonWriter uses the platform line separator
        String actual = outputStream.toString(StandardCharsets.UTF_8.name());

        assertEquals("JsonWriter.newLine() should write only a line separator with no indentation",
                     expected, actual);
    }
}
