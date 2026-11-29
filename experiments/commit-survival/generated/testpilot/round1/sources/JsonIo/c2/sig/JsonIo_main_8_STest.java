package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code main(String[])} method of {@link JsonIo}.
 * The test captures the standard output and verifies that the
 * usage/help text is printed when the method is invoked with
 * no command‑line arguments.
 */
public class JsonIo_main_8_STest {

    @Test
    public void testMain() {
        // Preserve the original System.out so we can restore it after the test
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // Invoke the main method with an empty argument list
            JsonIo.main(new String[0]);
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        // Convert captured output to a String for assertions
        String output = capturedOut.toString();

        // The JsonIo main method is expected to print a usage/help message
        // when called without arguments. Verify that the output contains
        // indicative keywords such as "Usage" or "jsonio".
        assertTrue("The output should contain a usage hint",
                output.contains("Usage") || output.toLowerCase().contains("jsonio"));
    }
}
