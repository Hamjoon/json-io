package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class JsonIo_main_11_SBUTest {

    @Test
    public void testMain() throws Exception {
        // Capture the standard output produced by JsonIo.main(...)
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos, true, "UTF-8"));

        try {
            // Execute the method under test
            JsonIo.main(new String[0]);
        } finally {
            // Restore the original System.out to avoid side‑effects on other tests
            System.setOut(originalOut);
        }

        // Convert the captured output to a String for verification
        String output = baos.toString("UTF-8");

        // 1. Verify that the header message containing the phrase
        //    "json-io supported conversions" was printed.
        assertTrue("Output should contain the header message",
                output.contains("json-io supported conversions"));

        // 2. Verify that a JSON‑like payload was printed.
        //    We look for a line that starts with '{' and ends with '}' (ignoring surrounding whitespace).
        boolean jsonFound = false;
        for (String line : output.split("\\R")) { // split on any line terminator
            String trimmed = line.trim();
            if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
                jsonFound = true;
                break;
            }
        }
        assertTrue("Output should contain a JSON‑like string", jsonFound);
    }
}
