package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_22_STest {

    @Test
    public void testFloatPointDouble() {
        // Verify the default behaviour (floatPointDouble flag should be false)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default floatPointDouble should be false", defaultOptions.isFloatPointDouble());

        // Enable the floatPointDouble option and verify that the flag is set
        ReadOptions doubleOptions = new ReadOptionsBuilder()
                                        .floatPointDouble()   // enable the option
                                        .build();
        assertTrue("After calling floatPointDouble() the flag must be true", doubleOptions.isFloatPointDouble());
    }
}
