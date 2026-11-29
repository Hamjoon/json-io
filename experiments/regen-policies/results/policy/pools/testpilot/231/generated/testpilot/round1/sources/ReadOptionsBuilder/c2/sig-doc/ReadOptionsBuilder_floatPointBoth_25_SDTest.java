package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SDTest {

    @Test
    public void testFloatPointBoth() {
        // Verify the default state (no floating‑point handling enabled)
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertFalse("By default floatPointDouble should be disabled", defaultOptions.isFloatPointDouble());
        assertFalse("By default floatPointBigDecimal should be disabled", defaultOptions.isFloatPointBigDecimal());

        // Enable both floating‑point handling modes
        ReadOptions bothOptions = new ReadOptionsBuilder()
                .floatPointBoth()
                .build();

        // Both flags must be true after calling floatPointBoth()
        assertTrue("floatPointDouble should be enabled after floatPointBoth()", bothOptions.isFloatPointDouble());
        assertTrue("floatPointBigDecimal should be enabled after floatPointBoth()", bothOptions.isFloatPointBigDecimal());
    }
}
