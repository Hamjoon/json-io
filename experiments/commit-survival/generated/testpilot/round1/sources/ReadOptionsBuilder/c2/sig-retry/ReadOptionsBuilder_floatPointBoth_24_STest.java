package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_STest {

    @Test
    public void testFloatPointBoth() {
        // Create a fresh builder – by default both flags should be false
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaults = builder.build();

        // The ReadOptions API exposes the flags via the plain‑named getters
        assertFalse("floatPointFloat should be false by default", defaults.floatPointFloat());
        assertFalse("floatPointDouble should be false by default", defaults.floatPointDouble());

        // Invoke the method under test and verify fluent return
        ReadOptionsBuilder returned = builder.floatPointBoth();
        assertSame("floatPointBoth should return the same builder instance", builder, returned);

        // Build the options again and verify both flags are now true
        ReadOptions result = builder.build();
        assertTrue("floatPointFloat should be true after floatPointBoth()", result.floatPointFloat());
        assertTrue("floatPointDouble should be true after floatPointBoth()", result.floatPointDouble());
    }
}
