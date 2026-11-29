package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests that {@link ReadOptionsBuilder#floatPointBoth()} configures the resulting {@code ReadOptions}
 * to enable both double and {@code BigDecimal} handling for floating‑point numbers.
 */
public class ReadOptionsBuilder_floatPointBoth_24_SDTest {

    @Test
    public void testFloatPointBoth() {
        // Build a ReadOptions instance with the floatPointBoth() configuration.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions readOptions = builder.floatPointBoth().build();

        // Verify that both flags are enabled via the public API.
        assertTrue("floatPointDouble should be enabled by floatPointBoth()", readOptions.isFloatPointDouble());
        assertTrue("floatPointBigDecimal should be enabled by floatPointBoth()", readOptions.isFloatPointBigDecimal());
    }
}
