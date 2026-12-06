package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_SBDTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable the BOTH floating‑point handling
        builder.floatPointBoth();

        // Build the options object to inspect the configuration
        ReadOptions options = builder.build();

        // Assert: the decimal type should be set to BOTH
        assertEquals(ReadOptions.Decimals.BOTH, options.getDecimalType());
    }
}
