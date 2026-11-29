package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(output);

        // Act: invoke the method under test
        jsonWriter.newLine();
        jsonWriter.flush(); // ensure any buffered data is written out

        // Assert: the writer should contain exactly a newline character ('\n')
        assertEquals("\n", output.toString(StandardCharsets.UTF_8.name()));
    }
}
