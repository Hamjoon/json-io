package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class JsonIo_main_8_SBDTest {

    @Test
    public void testMain() {
        // Preserve the original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(capturedOut)) {
            System.setOut(ps);

            // Invoke the main method with no arguments
            JsonIo.main(new String[0]);

            // Flush to make sure all data is written
            ps.flush();
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        String output = capturedOut.toString().trim();

        // The output should contain exactly two lines: the header and the JSON payload
        String[] lines = output.split("\\R", 2);
        assertEquals("Output should contain two lines", 2, lines.length);

        // Verify the header line
        assertEquals("json-io supported conversions (source type to target types):", lines[0].trim());

        // Verify that the second line looks like JSON (starts with '[' or '{')
        String jsonLine = lines[1].trim();
        assertTrue("JSON line should start with '[' or '{'",
                jsonLine.startsWith("[") || jsonLine.startsWith("{"));
        // Basic sanity: it should end with ']' or '}'
        assertTrue("JSON line should end with ']' or '}'",
                jsonLine.endsWith("]") || jsonLine.endsWith("}"));
    }
}
