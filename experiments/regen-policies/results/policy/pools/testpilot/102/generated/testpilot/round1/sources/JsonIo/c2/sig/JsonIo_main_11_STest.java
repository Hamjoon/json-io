package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo#main(String[])} entry point.
 */
public class JsonIo_main_11_STest {

    @Test
    public void testMain() {
        // Capture System.out so we can inspect what the main method prints.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // Invoke the main method with no arguments – this should not throw.
            JsonIo.main(new String[0]);
        } finally {
            // Restore the original System.out regardless of test outcome.
            System.setOut(originalOut);
        }

        // Convert the captured output to a String for assertions.
        String output = captured.toString();

        // The main method is expected to produce some user‑visible output (e.g., usage help).
        // Verify that the output is not null and contains at least one non‑whitespace character.
        assertNotNull("The output from JsonIo.main should not be null", output);
        assertThat("The output from JsonIo.main should contain visible text",
                output.trim().length(), Matchers.greaterThan(0));
    }
}
