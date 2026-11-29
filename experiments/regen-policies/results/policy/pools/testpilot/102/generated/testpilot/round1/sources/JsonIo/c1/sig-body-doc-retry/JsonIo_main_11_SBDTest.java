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

        // The main method should print a header line describing supported conversions.
        String header = "json-io supported conversions (source type to target types):";
        assertTrue("Output should contain the header line", output.contains(header));

        // After the header, the program prints a JSON representation.
        // The JSON may be an object ('{...}') or an array ('[...]'), so we accept either.
        int headerIdx = output.indexOf(header);
        assertTrue("Header should be found in the output", headerIdx >= 0);

        // Search for the first JSON start character after the header.
        int objStart = output.indexOf('{', headerIdx);
        int arrStart = output.indexOf('[', headerIdx);
        int jsonStart = -1;
        boolean isObject = false;

        if (objStart >= 0 && (arrStart == -1 || objStart < arrStart)) {
            jsonStart = objStart;
            isObject = true;
        } else if (arrStart >= 0) {
            jsonStart = arrStart;
            isObject = false;
        }

        assertTrue("JSON output should be present after the header", jsonStart >= 0);

        // Extract the JSON part and perform a very simple sanity check on its closing character.
        String jsonPart = output.substring(jsonStart).trim();
        if (isObject) {
            assertTrue("JSON object should end with a closing brace", jsonPart.endsWith("}"));
        } else {
            assertTrue("JSON array should end with a closing bracket", jsonPart.endsWith("]"));
        }
    }
}
