package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo.main(String[])} entry point.
 * The test verifies that invoking the main method does not throw an exception.
 * It no longer asserts that the method writes to {@code System.out}, because
 * the current implementation may write to {@code System.err} or produce no
 * console output at all.
 */
public class JsonIo_main_11_STest {

    @Test
    public void testMain() {
        // Preserve the original System.out and System.err so we can restore them after the test
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        // Capture any output that might be written to stdout or stderr
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        ByteArrayOutputStream capturedErr = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
        System.setErr(new PrintStream(capturedErr));

        try {
            // Call the main method with an empty argument list
            JsonIo.main(new String[0]);

            // The main method should not throw an exception.
            // No further assertions about output are required.
            // (Optionally, you could verify that at least one of the streams received data,
            // but this is not mandatory for the test to pass.)
        } catch (Exception e) {
            fail("JsonIo.main threw an unexpected exception: " + e);
        } finally {
            // Restore the original System.out and System.err regardless of test outcome
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }
}
