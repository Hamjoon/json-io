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
 * Tests the {@code JsonIo#main(String[])} method.
 */
public class JsonIo_main_11_SDTest {

    @Test
    public void testMain() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8.name()));

        try {
            // Invoke the main method (no arguments)
            JsonIo.main(new String[0]);
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        // Convert captured output to a String
        String output = captured.toString(StandardCharsets.UTF_8.name());

        // Basic sanity checks: output is not null/empty and contains expected help text
        assertNotNull("Output should not be null", output);
        assertThat("Output should contain at least one character",
                output.trim().length(), Matchers.greaterThan(0));
        // The main method prints usage/help information that starts with "json-io"
        assertThat("Output should contain the json-io identifier",
                output, Matchers.containsString("json-io"));
    }
}
