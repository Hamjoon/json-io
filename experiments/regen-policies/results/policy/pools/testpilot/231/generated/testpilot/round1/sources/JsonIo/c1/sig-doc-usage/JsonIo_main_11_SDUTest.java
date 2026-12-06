package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code main(String[])} method of {@link JsonIo}.
 * The test verifies that invoking the method does not throw an exception
 * and that it writes some output to {@code System.out}.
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

        // The main method should produce some output (the JSON representation of type conversions)
        assertFalse("JsonIo.main() should produce non‑empty output", output.isEmpty());

        // A very light sanity check: the output is expected to be valid JSON (starts with '{' or '[')
        // This does not guarantee full JSON validity but guards against completely unrelated output.
        assertTrue("Output should start with a JSON object or array",
                output.startsWith("{") || output.startsWith("["));
    }
}
