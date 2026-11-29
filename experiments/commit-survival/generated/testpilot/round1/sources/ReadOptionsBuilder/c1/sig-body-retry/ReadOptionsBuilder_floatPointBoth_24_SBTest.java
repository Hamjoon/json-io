package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_SBTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options object
        ReadOptions options = builder.floatPointBoth().build();

        // Assert: the decimal type must be set to BOTH
        // ReadOptions now exposes the configured decimal type via a public getter.
        assertEquals(ReadOptions.Decimals.BOTH, options.getDecimalType());
    }
}
