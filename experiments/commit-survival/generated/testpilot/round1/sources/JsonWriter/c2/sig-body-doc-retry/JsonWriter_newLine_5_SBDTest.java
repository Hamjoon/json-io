package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(out);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the writer should have written exactly a newline character.
        // The implementation of newLine() delegates to tab(out, 0) which, for depth 0,
        // writes only a line‑feed character.
        String result = out.toString(StandardCharsets.UTF_8.name());
        assertEquals("\n", result);
    }
}
