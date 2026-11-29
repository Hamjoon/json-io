package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_SDTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable both floating‑point handling options
        builder.floatPointBoth();
        ReadOptions options = builder.create();

        // Assert – both flags must be true
        assertTrue("floatPointDouble should be enabled by floatPointBoth()", options.isFloatPointDouble());
        assertTrue("floatPointBigDecimal should be enabled by floatPointBoth()", options.isFloatPointBigDecimal());
    }
}
