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
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(out);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should have written a single newline character
        assertEquals("\n", out.toString(StandardCharsets.UTF_8.name()));
    }
}
