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
        StringWriter sink = new StringWriter();
        JsonWriter writer = new JsonWriter(sink);

        // Act: invoke newLine() once
        writer.newLine();

        // Assert: the output should contain exactly one line‑separator character.
        String firstCall = sink.toString();
        assertEquals("Expected a single line separator after first call", "\n", firstCall);

        // Act: invoke newLine() a second time
        writer.newLine();

        // Assert: the output should now contain two line‑separator characters in sequence.
        String secondCall = sink.toString();
        assertEquals("Expected two line separators after second call", "\n\n", secondCall);
    }
}
