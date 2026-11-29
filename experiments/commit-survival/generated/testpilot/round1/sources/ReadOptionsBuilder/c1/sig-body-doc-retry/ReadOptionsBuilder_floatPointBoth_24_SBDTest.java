package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_SBDTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder for write options (the float‑point handling
        // is a write‑side configuration)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the BOTH floating‑point handling
        builder.floatPointBoth();

        // Build the options object to inspect the configuration
        WriteOptions options = builder.build();

        // Assert: the decimal type should be set to BOTH
        assertEquals(WriteOptions.Decimals.BOTH, options.getDecimalType());
    }
}
