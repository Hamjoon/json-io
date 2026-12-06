package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SBDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Build options with allowNanAndInfinity set to true
        ReadOptions optionsTrue = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();

        // Build options with allowNanAndInfinity set to false
        ReadOptions optionsFalse = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();

        // Verify the flag was correctly stored using the public accessor
        assertTrue("allowNanAndInfinity should be true when set to true",
                optionsTrue.isAllowNanAndInfinity());
        assertFalse("allowNanAndInfinity should be false when set to false",
                optionsFalse.isAllowNanAndInfinity());
    }
}
