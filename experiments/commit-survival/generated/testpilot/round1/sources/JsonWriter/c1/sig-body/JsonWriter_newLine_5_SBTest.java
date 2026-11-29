package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a StringWriter to capture the output of JsonWriter
        StringWriter stringWriter = new StringWriter();

        // JsonWriter has a constructor that accepts a Writer.
        // The default constructor settings are sufficient for this test.
        JsonWriter jsonWriter = new JsonWriter(stringWriter);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should now contain a line‑separator character.
        // JsonWriter uses the platform line separator, so we check for either "\n" or "\r\n".
        String output = stringWriter.toString();
        assertNotNull("Output should not be null", output);
        assertTrue("Output should contain a line separator",
                output.contains("\n") || output.contains("\r"));
    }
}
