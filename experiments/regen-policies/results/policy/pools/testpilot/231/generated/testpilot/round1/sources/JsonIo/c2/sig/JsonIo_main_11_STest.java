package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code JsonIo#main(String[])} entry point.
 * The test simply invokes the method with an empty argument list and
 * verifies that it completes without throwing an exception and that
 * it writes something sensible (either a usage/help message or nothing)
 * to {@code System.out}.
 */
public class JsonIo_main_11_STest {

    @Test
    public void testMain() {
        // Capture the current System.out so we can restore it later.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured));

        try {
            // Invoke the main method with no arguments.
            JsonIo.main(new String[0]);
        } finally {
            // Always restore the original System.out, even if the test fails.
            System.setOut(originalOut);
        }

        // Convert the captured output to a String for inspection.
        String output = captured.toString();

        // The main method is expected to either print a usage/help message
        // (which typically contains the class name) or produce no output at all.
        // We assert that the output is either empty or contains the word "JsonIo".
        assertThat(output,
                Matchers.anyOf(
                        Matchers.isEmptyString(),
                        Matchers.containsString("JsonIo")
                ));
    }
}
