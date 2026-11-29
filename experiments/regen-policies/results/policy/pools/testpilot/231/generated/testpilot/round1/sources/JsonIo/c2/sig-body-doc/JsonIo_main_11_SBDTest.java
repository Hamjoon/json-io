package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo#main(String[])} method.
 * The method logs a JSON representation of supported type conversions.
 * This test captures the console output (both stdout and stderr) and verifies that
 * the expected log message appears, ensuring the method executes without throwing
 * an exception.
 */
public class JsonIo_main_11_SBDTest {

    @Test
    public void testMain() {
        // Preserve original streams
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        // Capture both stdout and stderr (java.util.logging defaults to stderr)
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        ByteArrayOutputStream errCapture = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outCapture));
        System.setErr(new PrintStream(errCapture));

        try {
            // Invoke the main method with no arguments
            JsonIo.main(new String[0]);
        } finally {
            // Restore original streams even if the test fails
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        // Combine captured output
        String combinedOutput = outCapture.toString() + errCapture.toString();

        // Verify that the expected log line is present
        assertThat(combinedOutput,
                Matchers.containsString("json-io supported conversions"));
    }
}
