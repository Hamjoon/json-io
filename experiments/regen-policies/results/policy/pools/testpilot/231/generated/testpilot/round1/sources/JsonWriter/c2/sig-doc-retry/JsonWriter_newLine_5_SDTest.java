package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act & Assert: first call to newLine() should add a single newline character
        jsonWriter.newLine();
        assertEquals("\n", baos.toString(StandardCharsets.UTF_8.name()));

        // Act & Assert: a second call should append another newline, resulting in two in total
        jsonWriter.newLine();
        assertEquals("\n\n", baos.toString(StandardCharsets.UTF_8.name()));
    }
}
