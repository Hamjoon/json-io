package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_main_11_SBUTest {

    @Test
    public void testMain() {
        // The main method should execute without throwing any exceptions.
        // It logs information about supported conversions; we only verify that the call completes.
        try {
            JsonIo.main(new String[0]);
        } catch (Exception e) {
            fail("JsonIo.main threw an unexpected exception: " + e);
        }
    }
}
