package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: create a JsonWriter that writes to a ByteArrayOutputStream
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(outputStream);

        // Pre‑condition: the underlying buffer should be empty
        assertEquals("Pre‑condition failed: buffer not empty", "", outputStream.toString(StandardCharsets.UTF_8.name()));

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: a single newline character should have been appended
        assertEquals("newLine() should append a newline character",
                "\n",
                outputStream.toString(StandardCharsets.UTF_8.name()));
    }
}
