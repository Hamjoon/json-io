package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo#main(String[])} entry point.
 * The test simply verifies that invoking the main method with no arguments
 * does not throw an exception and produces some output (e.g., usage/help text).
 */
public class JsonIo_main_11_SUTest {

    @Test
    public void testMain() {
        // Capture System.out so we can inspect what the main method prints.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // Invoke the main method with an empty argument list.
            JsonIo.main(new String[0]);
        } catch (Throwable t) {
            // Any throwable is a test failure – the main method should handle empty args gracefully.
            fail("JsonIo.main threw an unexpected exception: " + t);
        } finally {
            // Restore the original System.out regardless of test outcome.
            System.setOut(originalOut);
        }

        // Convert captured output to a string for assertions.
        String output = capturedOut.toString();

        // Verify that something was printed (e.g., usage information or a prompt).
        assertThat("Expected JsonIo.main to produce some console output", output, not(isEmptyOrNullString()));
    }
}
