package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class JsonIo_main_11_SBDTest {

    @Test
    public void testMain() {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Invoke the main method with no arguments
            JsonIo.main(new String[0]);
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        String output = baos.toString();

        // The main method should print a header line and a JSON representation.
        assertTrue("Output should contain the header line",
                output.contains("json-io supported conversions (source type to target types):"));
        // The JSON output should start with a '{' after the header line.
        // Find the first '{' character after the header.
        int jsonStart = output.indexOf('{');
        assertTrue("JSON output should be present", jsonStart >= 0);
        // A very simple sanity check: the JSON should end with a '}' (ignoring trailing whitespace).
        String jsonPart = output.substring(jsonStart).trim();
        assertTrue("JSON output should end with a closing brace", jsonPart.endsWith("}"));
    }
}
