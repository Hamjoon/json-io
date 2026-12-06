package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_newLine_5_SBTest {

    @Test
    public void testNewLine() throws Exception {
        // Arrange: a writer that captures the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter jsonWriter = new JsonWriter(baos);

        // Act: invoke the method under test
        jsonWriter.newLine();

        // Assert: the output should consist solely of a line‑separator (no indentation)
        String result = new String(baos.toByteArray(), StandardCharsets.UTF_8);

        // The result must not be null
        assertNotNull("Resulting string should not be null", result);

        // It should contain a line separator (either "\n", "\r" or "\r\n")
        boolean containsLineSep = result.contains("\n") || result.contains("\r");
        assertTrue("Result should contain a line separator", containsLineSep);

        // After trimming whitespace the string should be empty (no extra characters)
        assertEquals("Result should contain only the line separator", "", result.trim());

        // The length should be either 1 ("\\n" or "\\r") or 2 ("\\r\\n")
        int len = result.length();
        assertTrue("Result length should be 1 or 2 characters", len == 1 || len == 2);
    }
}
