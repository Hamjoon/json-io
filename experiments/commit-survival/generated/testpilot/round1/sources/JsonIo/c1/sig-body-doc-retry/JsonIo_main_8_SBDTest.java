package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class JsonIo_main_8_SBDTest {

    @Test
    public void testMain() throws Exception {
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(captured, true, StandardCharsets.UTF_8.name())) {
            System.setOut(ps);
            // Invoke the method under test
            JsonIo.main(new String[0]);
        } finally {
            System.setOut(originalOut);
        }

        String output = captured.toString(StandardCharsets.UTF_8.name());

        // Verify that the expected header line is printed
        assertTrue("Output should contain the header line",
                output.contains("json-io supported conversions (source type to target types):"));

        // Locate the JSON array in the output
        int start = output.indexOf('[');
        int end   = output.lastIndexOf(']');
        assertTrue("Output should contain a JSON array", start != -1 && end != -1 && end > start);

        String json = output.substring(start, end + 1);

        // Ensure the JSON is syntactically valid by parsing it back
        Object parsed = JsonIo.fromJson(json, Object.class);
        assertNotNull("Parsed JSON should not be null", parsed);
    }
}
