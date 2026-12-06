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
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(sink);

        // Act: invoke newLine() once
        writer.newLine();

        // Assert: the output should contain exactly one line‑separator character.
        String firstCall = sink.toString(StandardCharsets.UTF_8.name());
        assertEquals("Expected a single line separator after first call", "\n", firstCall);

        // Act: invoke newLine() a second time
        writer.newLine();

        // Assert: the output should now contain two line‑separator characters in sequence.
        String secondCall = sink.toString(StandardCharsets.UTF_8.name());
        assertEquals("Expected two line separators after second call", "\n\n", secondCall);
    }
}
