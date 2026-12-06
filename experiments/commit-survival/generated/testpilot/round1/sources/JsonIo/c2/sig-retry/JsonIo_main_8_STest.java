package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code main(String[])} method of {@link JsonIo}.
 * The test captures both {@code System.out} and {@code System.err}
 * because the usage/help text may be written to either stream.
 * It then verifies that the captured output contains a usage hint.
 */
public class JsonIo_main_8_STest {

    @Test
    public void testMain() {
        // Preserve the original System.out and System.err so we can restore them later
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        // Capture everything that is printed to either stream
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream captureStream = new PrintStream(captured);
        System.setOut(captureStream);
        System.setErr(captureStream);

        try {
            // Invoke the main method with an empty argument list
            JsonIo.main(new String[0]);
        } finally {
            // Restore the original streams regardless of test outcome
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        // Convert captured output to a String for assertions
        String output = captured.toString();

        // The JsonIo main method is expected to print a usage/help message
        // when called without arguments. Verify that the output contains
        // indicative keywords such as "Usage" or "jsonio".
        assertTrue(
                "The output should contain a usage hint, but was: \"" + output + "\"",
                output.contains("Usage") || output.toLowerCase().contains("jsonio")
        );
    }
}
