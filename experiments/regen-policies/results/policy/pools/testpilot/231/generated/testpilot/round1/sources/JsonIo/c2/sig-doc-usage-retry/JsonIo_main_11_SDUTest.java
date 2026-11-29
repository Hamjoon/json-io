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
 * Tests for {@link JsonIo#main(String[])}.
 */
public class JsonIo_main_11_SDUTest {

    @Test
    public void testMain() {
        // Preserve the original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testOut = new PrintStream(baos, true, StandardCharsets.UTF_8);
        System.setOut(testOut);

        try {
            // Invoke the main method with no arguments
            JsonIo.main(new String[0]);

            // Flush and capture the output
            testOut.flush();
            // Use a constructor that does not throw UnsupportedEncodingException
            String output = new String(baos.toByteArray(), StandardCharsets.UTF_8);

            // Basic sanity checks: output should not be null/empty and should contain JSON braces
            assertNotNull("Output from JsonIo.main should not be null", output);
            assertFalse("Output from JsonIo.main should not be empty", output.trim().isEmpty());
            assertThat("Output should look like JSON (contain opening brace)", output, Matchers.containsString("{"));
            assertThat("Output should look like JSON (contain closing brace)", output, Matchers.containsString("}"));
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
