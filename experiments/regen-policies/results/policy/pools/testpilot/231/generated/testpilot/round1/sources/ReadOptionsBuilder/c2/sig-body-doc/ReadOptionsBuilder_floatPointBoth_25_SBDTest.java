package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SBDTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH decimal handling
        builder.floatPointBoth();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the decimalType should be set to BOTH
        // The test class is in the same package, so we can access package‑private fields directly.
        assertEquals(ReadOptions.Decimals.BOTH, options.decimalType);
    }
}
