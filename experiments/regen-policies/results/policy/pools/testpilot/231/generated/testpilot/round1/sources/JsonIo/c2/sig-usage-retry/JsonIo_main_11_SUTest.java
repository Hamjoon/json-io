package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonIo#main(String[])} entry point.
 */
public class JsonIo_main_11_SUTest {

    @Test
    public void testMainRunsWithoutException() throws Exception {
        // Capture System.out so the test output stays clean.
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

        // The method should not throw; we only verify that we obtained a (possibly empty) string.
        String output = captured.toString(StandardCharsets.UTF_8.name());
        assertNotNull("The captured output should not be null", output);
    }
}
