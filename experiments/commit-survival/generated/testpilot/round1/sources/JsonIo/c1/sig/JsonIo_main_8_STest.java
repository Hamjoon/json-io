package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class JsonIo_main_8_STest {

    @Test
    public void testMain() {
        // Capture System.out to verify that the main method produces some output
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
        try {
            // Invoke the main method with no arguments – it should not throw an exception
            JsonIo.main(new String[0]);
        } catch (Exception e) {
            fail("JsonIo.main threw an unexpected exception: " + e);
        } finally {
            // Restore the original System.out
            System.setOut(originalOut);
        }

        // Verify that something was written to standard output
        String output = capturedOut.toString();
        assertThat("Expected main() to produce some console output", output,
                Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
