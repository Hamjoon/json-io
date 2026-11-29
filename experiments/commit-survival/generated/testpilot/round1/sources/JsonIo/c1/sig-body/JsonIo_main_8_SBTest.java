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
 * Tests the {@code JsonIo.main(String[])} method.
 */
public class JsonIo_main_8_SBTest {

    @Test
    public void testMain() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(captured, true, StandardCharsets.UTF_8.name())) {
            System.setOut(ps);
            // Invoke the method under test
            JsonIo.main(new String[0]);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        String output = captured.toString(StandardCharsets.UTF_8.name());

        // Verify that the header line is printed
        String header = "json-io supported conversions (source type to target types):";
        assertThat(output, Matchers.containsString(header));

        // Verify that a JSON representation follows the header.
        // The JSON printed by JsonIo is a pretty‑printed object, so it should contain at least one opening brace.
        int headerIdx = output.indexOf(header);
        assertTrue("Header not found in output", headerIdx >= 0);
        String afterHeader = output.substring(headerIdx + header.length()).trim();

        // The JSON should start with a '{' (object) or '[' (array). JsonIo prints an object.
        assertThat(afterHeader, Matchers.matchesPattern("(?s)\\{.*\\}"));
    }
}
