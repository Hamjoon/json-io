package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(outputStream);

        // Act: invoke the method under test
        jsonWriter.newLine();
        jsonWriter.flush();   // ensure any buffered data is written out

        // Assert: the only thing written should be a newline character
        String result = outputStream.toString(StandardCharsets.UTF_8.name());
        assertEquals("\n", result);
    }
}
