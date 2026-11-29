package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.fail;

/**
 * Test class for {@link JsonIo#main(String[])}.
 */
public class JsonIo_main_11_SBDUTest {

    @Test
    public void testMain() {
        // The main method should execute without throwing any exception.
        // It prints information to the logger; we only verify that the call completes.
        try {
            JsonIo.main(new String[0]);
        } catch (Throwable t) {
            fail("JsonIo.main threw an unexpected exception: " + t);
        }
    }
}
