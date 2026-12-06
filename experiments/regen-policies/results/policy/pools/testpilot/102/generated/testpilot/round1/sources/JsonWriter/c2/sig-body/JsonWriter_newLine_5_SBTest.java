package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture output from JsonWriter
        StringWriter stringWriter = new StringWriter();
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the output should consist of a single line separator (no indentation)
        String expected = System.lineSeparator(); // JsonWriter uses the platform line separator
        assertEquals("JsonWriter.newLine() should write only a line separator with no indentation",
                     expected, stringWriter.toString());
    }
}
