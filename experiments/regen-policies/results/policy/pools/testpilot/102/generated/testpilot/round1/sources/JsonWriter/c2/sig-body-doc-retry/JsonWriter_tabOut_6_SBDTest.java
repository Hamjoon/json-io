package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_tabOut_6_SBDTest {

    @Test
    public void testTabOut() throws Exception {
        // Arrange: a ByteArrayOutputStream to capture the output of JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: call tabOut once and capture the output
        jsonWriter.tabOut();
        String firstCall = baos.toString(StandardCharsets.UTF_8.name());

        // Assert: the first call should produce at least a newline (the exact
        // indentation characters depend on the implementation, but a newline is guaranteed)
        assertNotNull(firstCall);
        assertTrue("First call should contain a line break",
                firstCall.contains("\n") || firstCall.contains("\r"));

        // Act: call tabOut a second time (now the indentation level should be deeper)
        jsonWriter.tabOut();
        String secondCall = baos.toString(StandardCharsets.UTF_8.name());

        // Assert: after the second call the output should contain a deeper indentation.
        // We look for a newline followed by at least one whitespace character.
        int lastNewlineIdx = secondCall.lastIndexOf('\n');
        assertTrue("Output should contain a newline after second call", lastNewlineIdx >= 0);
        String afterNewline = secondCall.substring(lastNewlineIdx + 1);
        assertTrue("Indentation after second tabOut should be non‑empty whitespace",
                afterNewline.matches("^\\s+$"));
    }
}
