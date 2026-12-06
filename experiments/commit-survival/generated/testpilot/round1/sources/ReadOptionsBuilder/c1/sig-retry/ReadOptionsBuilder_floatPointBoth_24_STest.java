package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_STest {

    @Test
    public void testFloatPointBoth() {
        // Build options with the floatPointBoth() convenience method
        ReadOptions optionsWithBoth = new ReadOptionsBuilder()
                .floatPointBoth()
                .build();

        // Verify that both flags are enabled
        assertTrue("floatPointNumbers should be enabled by floatPointBoth()", optionsWithBoth.isFloatPointNumbersEnabled());
        assertTrue("floatPointDoubles should be enabled by floatPointBoth()", optionsWithBoth.isFloatPointDoublesEnabled());

        // Build a default options instance (no call to floatPointBoth)
        ReadOptions defaultOptions = new ReadOptionsBuilder()
                .build();

        // Verify that the default flags are disabled
        assertFalse("floatPointNumbers should be disabled by default", defaultOptions.isFloatPointNumbersEnabled());
        assertFalse("floatPointDoubles should be disabled by default", defaultOptions.isFloatPointDoublesEnabled());
    }
}
