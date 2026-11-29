package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class JsonIo_main_11_SDTest {

    @Test
    public void testMain() {
        // Capture the current System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream captureOut = new PrintStream(baos);
        try {
            System.setOut(captureOut);
            // Invoke the main method with an empty argument list
            JsonIo.main(new String[0]);
        } finally {
            // Restore the original System.out no matter what happens
            System.setOut(originalOut);
            captureOut.close();
        }

        String output = baos.toString().trim();

        // The main method should produce some output; it must not be empty
        assertFalse("JsonIo.main() produced no output", output.isEmpty());

        // The output is expected to be JSON; a simple sanity check is that it contains a '{' character
        assertTrue("JsonIo.main() output does not appear to be JSON", output.contains("{"));
    }
}
