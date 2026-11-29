package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo#main(String[])} method.
 * The test captures the standard output produced by the main method and verifies that
 * the method completes without throwing any exception. The output is allowed to be empty,
 * because {@code JsonIo.main} may not always write to {@code System.out} when invoked
 * with no arguments.
 */
public class JsonIo_main_11_SDTest {

    @Test
    public void testMain() {
        // Preserve the original System.out so we can restore it after the test
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        try {
            // Redirect System.out to capture the output of JsonIo.main(...)
            System.setOut(new PrintStream(capturedOut));

            // Invoke the main method with an empty argument list
            JsonIo.main(new String[0]);

            // Flush to make sure all data is written to the ByteArrayOutputStream
            System.out.flush();

            // Convert captured bytes to a String for assertions
            String output = capturedOut.toString("UTF-8");

            // The main method should not throw an exception and the captured output
            // string should be non‑null (it may be empty, which is acceptable).
            assertNotNull("Output should not be null", output);
        } catch (Exception e) {
            fail("JsonIo.main threw an unexpected exception: " + e);
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
