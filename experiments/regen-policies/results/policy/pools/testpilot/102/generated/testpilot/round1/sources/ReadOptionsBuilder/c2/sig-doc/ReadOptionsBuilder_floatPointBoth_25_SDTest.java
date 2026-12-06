package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SDTest {

    @Test
    public void testFloatPointBoth() {
        // Build a ReadOptions instance with the default configuration
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        // By default, neither double nor BigDecimal handling should be enabled
        assertFalse("Default should not enable double handling", defaultOptions.isFloatPointDouble());
        assertFalse("Default should not enable BigDecimal handling", defaultOptions.isFloatPointBigDecimal());

        // Enable both floating‑point handling modes
        ReadOptions bothOptions = new ReadOptionsBuilder()
                .floatPointBoth()   // the method under test
                .build();

        // Verify that both flags are now true
        assertTrue("floatPointBoth() should enable double handling", bothOptions.isFloatPointDouble());
        assertTrue("floatPointBoth() should enable BigDecimal handling", bothOptions.isFloatPointBigDecimal());
    }
}
