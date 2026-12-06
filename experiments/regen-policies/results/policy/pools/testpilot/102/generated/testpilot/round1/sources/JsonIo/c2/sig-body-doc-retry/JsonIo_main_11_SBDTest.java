package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo.main(String[])} method.
 * The method prints a description line followed by a JSON document that lists all supported
 * type conversions. This test captures the standard output (and error) streams, invokes the
 * method and verifies that the expected markers are present in the output.
 */
public class JsonIo_main_11_SBDTest {

    @Test
    public void testMain() {
        // Preserve the original System.out and System.err so we can restore them later
        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        // Capture everything that is written to either System.out or System.err
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(captured)) {
            System.setOut(ps);
            System.setErr(ps);

            // Invoke the main method with an empty argument list
            JsonIo.main(new String[0]);

            // Ensure all data is flushed into the ByteArrayOutputStream
            ps.flush();
        } finally {
            // Restore the original streams regardless of test outcome
            System.setOut(originalOut);
            System.setErr(originalErr);
        }

        String output = captured.toString();

        // The output should start with the static description line
        assertThat(output,
                Matchers.startsWith("json-io supported conversions (source type to target types):"));

        // Verify that the output contains at least one known source type.
        // For example, the primitive type "int" is commonly present.
        assertThat(output, Matchers.containsString("\"int\""));
    }
}
