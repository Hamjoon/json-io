package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SBDTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BOTH floating‑point handling and build the options
        ReadOptions options = builder.floatPointBoth().build();

        // Assert: the decimal type should be set to BOTH
        assertEquals("Decimal type should be BOTH after calling floatPointBoth()",
                     ReadOptions.Decimals.BOTH,
                     options.getDecimalType());
    }
}
