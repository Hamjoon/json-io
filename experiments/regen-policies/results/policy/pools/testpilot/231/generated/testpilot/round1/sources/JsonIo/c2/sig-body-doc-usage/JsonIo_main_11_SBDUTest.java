package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_main_11_SBDUTest {

    @Test
    public void testMain() {
        try {
            // Invoke the main method with an empty argument list.
            JsonIo.main(new String[0]);
        } catch (Exception e) {
            // If any exception is thrown, the test should fail.
            fail("JsonIo.main threw an unexpected exception: " + e);
        }
        // If we reach this point, the method executed without error.
        assertTrue(true);
    }
}
