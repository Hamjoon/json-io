package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link JsonWriter#newLine()}.
 */
public class JsonWriter_newLine_5_SDTest {

    @Test
    public void testNewLine() throws IOException {
        // Arrange: a ByteArrayOutputStream to capture output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jw = new JsonWriter(baos);

        // Helper to read current content as a String
        java.util.function.Supplier<String> currentOutput = () ->
                new String(baos.toByteArray(), StandardCharsets.UTF_8);

        // Pre‑condition: writer is empty
        assertEquals("", currentOutput.get());

        // Act & Assert: first call adds a single newline
        jw.newLine();
        assertEquals("\n", currentOutput.get());

        // Act & Assert: second call adds another newline
        jw.newLine();
        assertEquals("\n\n", currentOutput.get());
    }
}
