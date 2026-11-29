package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo.main(String[])} entry point.
 * The test captures the standard output produced by the main method
 * and verifies that something is written (i.e., the method executes
 * without throwing an exception and produces non‑empty output).
 */
public class JsonIo_main_11_STest {

    @Test
    public void testMain() throws Exception {
        // Capture System.out
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(capturedOut));

        try {
            // Invoke the main method with no arguments
            JsonIo.main(new String[0]);
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        // Convert captured output to a String for assertions
        String output = capturedOut.toString();

        // Basic sanity checks: output should not be null and should contain at least one character
        assertNotNull("The captured output should not be null", output);
        assertThat("The captured output should contain some text", output.length(), Matchers.greaterThan(0));
    }
}
