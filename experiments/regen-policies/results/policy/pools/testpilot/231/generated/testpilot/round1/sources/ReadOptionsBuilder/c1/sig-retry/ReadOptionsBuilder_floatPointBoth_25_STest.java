package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_STest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder with default settings
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable both float and double handling
        ReadOptions options = builder.floatPointBoth().build();

        // Assert: both flags should be true
        // The current ReadOptions API exposes the flags via the
        // isFloatPointFloatEnabled() and isFloatPointDoubleEnabled() methods.
        assertTrue("floatPointFloat should be enabled after floatPointBoth()", 
                   options.isFloatPointFloatEnabled());
        assertTrue("floatPointDouble should be enabled after floatPointBoth()", 
                   options.isFloatPointDoubleEnabled());
    }
}
