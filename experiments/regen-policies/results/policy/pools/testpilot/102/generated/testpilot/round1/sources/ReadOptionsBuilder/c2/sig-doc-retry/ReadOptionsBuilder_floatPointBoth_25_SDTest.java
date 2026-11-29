package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SDTest {

    @Test
    public void testFloatPointBoth() {
        // Build a ReadOptions instance with the default configuration
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();

        // By default, neither double nor BigDecimal handling should be enabled
        // The actual accessor names in the current library version are
        // isFloatPointDoubleEnabled() and isFloatPointBigDecimalEnabled().
        assertFalse("Default should not enable double handling",
                defaultOptions.isFloatPointDoubleEnabled());
        assertFalse("Default should not enable BigDecimal handling",
                defaultOptions.isFloatPointBigDecimalEnabled());

        // Enable both floating‑point handling modes
        ReadOptions bothOptions = new ReadOptionsBuilder()
                .floatPointBoth()   // the method under test
                .build();

        // Verify that both flags are now true
        assertTrue("floatPointBoth() should enable double handling",
                bothOptions.isFloatPointDoubleEnabled());
        assertTrue("floatPointBoth() should enable BigDecimal handling",
                bothOptions.isFloatPointBigDecimalEnabled());
    }
}
