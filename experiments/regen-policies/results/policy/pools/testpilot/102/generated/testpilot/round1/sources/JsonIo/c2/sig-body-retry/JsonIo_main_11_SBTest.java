package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class JsonIo_main_11_SBTest {

    @Test
    public void testMain() throws Exception {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(baos, true, StandardCharsets.UTF_8.name()));
            JsonIo.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String output = baos.toString(StandardCharsets.UTF_8);
        // Verify the header line is printed
        assertTrue("Output should contain the header line",
                output.contains("json-io supported conversions (source type to target types):"));

        // Find the start of the JSON payload (the line after the header)
        int headerIdx = output.indexOf("json-io supported conversions (source type to target types):");
        int jsonStartIdx = output.indexOf('\n', headerIdx);
        assertTrue("JSON payload should follow the header line", jsonStartIdx != -1 && jsonStartIdx + 1 < output.length());

        String jsonPart = output.substring(jsonStartIdx + 1).trim();
        // The JSON should start with '[' or '{' (the exact format is not asserted)
        assertTrue("JSON payload should start with '[' or '{'",
                jsonPart.startsWith("[") || jsonPart.startsWith("{"));
    }
}
