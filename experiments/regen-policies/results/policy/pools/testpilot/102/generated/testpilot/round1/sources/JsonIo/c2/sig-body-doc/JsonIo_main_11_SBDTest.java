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
 * type conversions. This test captures the standard output, invokes the method and verifies
 * that the expected markers are present in the output.
 */
public class JsonIo_main_11_SBDTest {

    @Test
    public void testMain() {
        // Save the original System.out so we can restore it after the test
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(capturedOut)) {
            System.setOut(ps);

            // Invoke the main method with an empty argument list
            JsonIo.main(new String[0]);

            // Flush to make sure all data is written to the ByteArrayOutputStream
            ps.flush();
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        String output = capturedOut.toString();

        // The first line should be the static description
        assertThat(output, Matchers.startsWith("json-io supported conversions (source type to target types):"));

        // The second line (and possibly more) should contain a JSON object.
        // We check for a typical JSON structure: it should start with a '{' after the newline.
        int firstBrace = output.indexOf('{');
        assertTrue("Output should contain a JSON object starting with '{'", firstBrace >= 0);
        assertTrue("JSON object should end with '}'", output.trim().endsWith("}"));

        // Verify that at least one known source type appears in the JSON.
        // For example, the primitive type "int" is commonly present.
        assertThat(output, Matchers.containsString("\"int\""));
    }
}
