package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code main(String[])} method of {@link JsonIo}.
 * The test verifies that invoking the method does not throw an exception
 * and that it either produces no output (as is the case when no arguments are supplied)
 * or, if it does produce output, that the output looks like JSON.
 */
public class JsonIo_main_11_SDUTest {

    @Test
    public void testMain() {
        // Capture the current System.out so we can restore it later
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        PrintStream mockOut = new PrintStream(captured, true);
        System.setOut(mockOut);

        try {
            // Invoke the main method with an empty argument list
            JsonIo.main(new String[0]);
        } finally {
            // Always restore the original System.out, even if the test fails
            System.setOut(originalOut);
        }

        // Convert captured output to a string for assertions
        String output = captured.toString().trim();

        // The main method should not throw an exception. It may or may not produce output.
        // If it does produce output, perform a very light sanity check that it looks like JSON.
        if (!output.isEmpty()) {
            assertTrue("If output is produced it should start with a JSON object or array",
                    output.startsWith("{") || output.startsWith("["));
        }
        // No further assertions – an empty output is also acceptable.
    }
}
