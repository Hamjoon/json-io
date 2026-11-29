package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#allowNanAndInfinity(boolean)}.
 */
public class ReadOptionsBuilder_allowNanAndInfinity_35_STest {

    @Test
    public void testAllowNanAndInfinity() {
        // Build with allowNanAndInfinity set to true
        ReadOptions optsTrue = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();

        // Verify the flag is true
        assertTrue("allowNanAndInfinity should be true when set to true", optsTrue.isAllowNanAndInfinity());

        // Build with allowNanAndInfinity set to false (use a fresh builder)
        ReadOptions optsFalse = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();

        // Verify the flag is false
        assertFalse("allowNanAndInfinity should be false when set to false", optsFalse.isAllowNanAndInfinity());
    }
}
