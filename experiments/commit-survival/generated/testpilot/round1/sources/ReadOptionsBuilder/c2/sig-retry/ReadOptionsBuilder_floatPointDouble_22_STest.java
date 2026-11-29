package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_22_STest {

    @Test
    public void testFloatPointDouble() {
        // Build default options – the flag should be false
        ReadOptionsBuilder defaultBuilder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = defaultBuilder.build();

        assertFalse("floatPointDouble should be false by default",
                defaultOptions.isFloatPointDouble());

        // Enable the float‑point‑as‑double option
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.floatPointDouble();               // the method under test
        ReadOptions options = builder.build();

        // Verify that the flag is now true
        assertTrue("floatPointDouble should be true after calling floatPointDouble()",
                options.isFloatPointDouble());
    }
}
