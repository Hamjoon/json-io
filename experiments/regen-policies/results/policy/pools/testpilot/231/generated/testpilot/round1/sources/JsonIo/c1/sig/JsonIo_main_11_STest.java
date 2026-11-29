package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo.main(String[])} entry point.
 * The test simply verifies that invoking the main method does not throw
 * an exception and that it writes something to {@code System.out}.
 */
public class JsonIo_main_11_STest {

    @Test
    public void testMain() {
        // Preserve the original System.out so we can restore it after the test
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // Call the main method with an empty argument list
            JsonIo.main(new String[0]);

            // Convert the captured output to a string for assertions
            String output = capturedOut.toString("UTF-8");

            // The main method should produce some output (e.g., usage information)
            // Verify that the output is not empty and contains a recognizable token.
            assertFalse("Expected some output from JsonIo.main()", output.isEmpty());

            // A typical token that appears in JsonIo's usage/help text is "JsonIo"
            // Adjust this token if the actual implementation differs.
            assertTrue("Output should contain the word 'JsonIo'", output.contains("JsonIo"));
        } catch (Exception e) {
            fail("JsonIo.main threw an unexpected exception: " + e);
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
