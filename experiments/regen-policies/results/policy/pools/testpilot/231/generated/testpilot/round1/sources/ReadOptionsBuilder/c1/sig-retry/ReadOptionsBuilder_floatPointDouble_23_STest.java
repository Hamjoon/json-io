package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_STest {

    @Test
    public void testFloatPointDouble() {
        // Create a fresh builder – by default the float‑point‑as‑double flag should be false
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse("By default floatPointDouble should be disabled", defaultOptions.isFloatPointAsDouble());

        // Enable the flag via the fluent method
        builder.floatPointDouble();
        ReadOptions doubleOptions = builder.build();
        assertTrue("After calling floatPointDouble() the flag must be enabled", doubleOptions.isFloatPointAsDouble());
    }
}
