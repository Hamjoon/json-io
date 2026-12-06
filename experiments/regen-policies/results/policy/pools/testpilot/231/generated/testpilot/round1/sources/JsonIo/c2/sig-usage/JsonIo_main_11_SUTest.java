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
 * Tests the {@code JsonIo#main(String[])} entry point.
 */
public class JsonIo_main_11_SUTest {

    @Test
    public void testMain() throws Exception {
        // Capture System.out so we can inspect what the main method prints.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8.name()));

        try {
            // Invoke the main method with no arguments – it should complete without throwing.
            JsonIo.main(new String[0]);
        } finally {
            // Restore the original System.out regardless of test outcome.
            System.setOut(originalOut);
        }

        // Convert the captured output to a String for assertions.
        String output = captured.toString(StandardCharsets.UTF_8.name());

        // Basic sanity checks: output should not be null and should contain something
        // indicative of the JsonIo utility (the exact wording is not guaranteed across versions).
        assertNotNull("The captured output should not be null", output);
        assertThat("The output should contain a hint that JsonIo ran",
                output,
                Matchers.anyOf(
                        Matchers.containsString("JsonIo"),
                        Matchers.containsString("Usage"),
                        Matchers.containsString("json")
                ));
    }
}
