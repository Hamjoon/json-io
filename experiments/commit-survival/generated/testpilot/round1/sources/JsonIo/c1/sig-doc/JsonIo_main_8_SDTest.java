package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class JsonIo_main_8_SDTest {

    @Test
    public void testMain() {
        // Preserve the original System.out so we can restore it after the test
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        try {
            // Redirect System.out to capture the output of JsonIo.main(...)
            System.setOut(new PrintStream(capturedOut));

            // Call the main method with no arguments (the most generic usage)
            JsonIo.main(new String[0]);

            // Convert captured bytes to a String for inspection
            String output = capturedOut.toString("UTF-8");

            // The main method should produce some output (usage information, examples, etc.)
            // We assert that the output is not empty and contains at least one expected keyword.
            assertNotNull("Output should not be null", output);
            assertFalse("Output should not be empty", output.trim().isEmpty());

            // A typical JsonIo main prints the word "JsonIo" or "usage" – check for one of them.
            // This makes the test robust even if the exact wording changes slightly.
            boolean containsExpected = output.contains("JsonIo") || output.toLowerCase().contains("usage");
            assertTrue("Output should contain 'JsonIo' or 'usage' keyword", containsExpected);
        } catch (Exception e) {
            fail("Calling JsonIo.main threw an exception: " + e);
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
