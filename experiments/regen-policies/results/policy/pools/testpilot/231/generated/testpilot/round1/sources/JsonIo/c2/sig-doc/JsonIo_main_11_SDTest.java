package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonIo#main(String[])} method.
 */
public class JsonIo_main_11_SDTest {

    @Test
    public void testMain() throws Exception {
        // Capture System.out
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8.name()));

        try {
            // Invoke the main method with no arguments
            JsonIo.main(new String[0]);
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        // Convert captured output to a String
        String output = baos.toString(StandardCharsets.UTF_8.name());

        // Basic sanity checks – output should not be null/empty and should look like JSON
        assertNotNull("Output should not be null", output);
        assertThat("Output should contain at least one character", output.trim().length(),
                Matchers.greaterThan(0));
        assertThat("Output should appear to be JSON (contain a '{' or '[')", output,
                Matchers.anyOf(
                        Matchers.containsString("{"),
                        Matchers.containsString("[")
                ));
    }
}
