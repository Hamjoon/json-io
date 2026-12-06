package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class JsonIo_main_11_SBTest {

    @Test
    public void testMain() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8.name())) {
            System.setOut(ps);
            // Invoke the method under test
            JsonIo.main(new String[0]);
        } catch (Exception e) {
            fail("Unexpected exception while invoking JsonIo.main: " + e);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        // Convert captured output to a string
        String output = baos.toString(StandardCharsets.UTF_8.name());

        // Verify that the expected header line is present
        assertThat(output, Matchers.containsString("json-io supported conversions"));

        // Locate the JSON payload in the output
        int jsonStart = output.indexOf('{');
        assertTrue("JSON payload not found in output", jsonStart >= 0);
        String jsonPayload = output.substring(jsonStart).trim();

        // Ensure the JSON payload can be parsed by JsonIo (valid JSON)
        try {
            // JsonIo provides a single‑argument fromJson that returns an Object
            Object parsed = JsonIo.fromJson(jsonPayload);
            assertNotNull("Parsed JSON should not be null", parsed);
        } catch (Exception e) {
            fail("Failed to parse JSON payload produced by JsonIo.main: " + e);
        }
    }
}
