package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_main_11_SBTest {

    @Test
    public void testMain() {
        // The main method prints supported conversions to the logger.
        // This test simply verifies that invoking the method with an empty
        // argument array completes without throwing any exception.
        try {
            JsonIo.main(new String[0]);
        } catch (Throwable t) {
            fail("JsonIo.main threw an unexpected exception: " + t);
        }
        // If we reach this point, the method executed successfully.
        assertTrue(true);
    }
}
