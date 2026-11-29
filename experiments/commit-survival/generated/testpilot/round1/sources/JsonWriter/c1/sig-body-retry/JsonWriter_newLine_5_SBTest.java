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
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // JsonWriter has a constructor that accepts an OutputStream.
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should now contain a line‑separator character.
        // JsonWriter uses the platform line separator, so we check for either "\n" or "\r".
        String output = baos.toString(StandardCharsets.UTF_8.name());
        assertNotNull("Output should not be null", output);
        assertTrue("Output should contain a line separator",
                output.contains("\n") || output.contains("\r"));
    }
}
