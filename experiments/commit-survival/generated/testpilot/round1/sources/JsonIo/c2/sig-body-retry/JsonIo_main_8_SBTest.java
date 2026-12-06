package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonIo.main(String[])} method.
 */
public class JsonIo_main_8_SBTest {

    @Test
    public void testMain() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream capture = new PrintStream(baos, true, StandardCharsets.UTF_8);
        System.setOut(capture);

        try {
            // Invoke the main method with no arguments
            JsonIo.main(new String[0]);
        } finally {
            // Restore original System.out even if the test fails
            System.setOut(originalOut);
        }

        // Convert captured output to a String
        String output = new String(baos.toByteArray(), StandardCharsets.UTF_8).trim();

        // The method prints two lines:
        // 1. A descriptive header
        // 2. A JSON representation of the supported conversions
        String[] lines = output.split("\\R"); // split on any line‑break

        // Verify we have at least two lines
        assertTrue("Expected at least two lines of output", lines.length >= 2);

        // 1. Verify the header line
        String header = lines[0];
        assertThat("Header line should describe the output",
                header, Matchers.containsString("json-io supported conversions (source type to target types):"));

        // 2. Verify the JSON line looks like JSON (starts with '[' or '{')
        String jsonLine = lines[1].trim();
        assertTrue("Second line should be JSON (start with '[' or '{')",
                jsonLine.startsWith("[") || jsonLine.startsWith("{"));

        // Optional: ensure the JSON can be parsed back into an object (basic sanity check)
        // Use the overload that only takes the JSON string, which is available in this version.
        try {
            Object parsed = JsonIo.fromJson(jsonLine);
            assertNotNull("Parsed JSON should not be null", parsed);
        } catch (Exception e) {
            fail("The printed JSON could not be parsed: " + e.getMessage());
        }
    }
}
