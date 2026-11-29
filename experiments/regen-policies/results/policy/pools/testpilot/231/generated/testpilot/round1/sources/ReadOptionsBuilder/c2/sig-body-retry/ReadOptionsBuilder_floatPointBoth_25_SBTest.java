package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code floatPointBoth()} method of {@link ReadOptionsBuilder}.
 * The method should set the {@code decimalType} of the built {@link ReadOptions}
 * to {@link ReadOptions.Decimals#BOTH}.
 */
public class ReadOptionsBuilder_floatPointBoth_25_SBTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.floatPointBoth();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the decimal type should be BOTH
        assertNotNull("decimalType should not be null", options.getDecimalType());
        assertEquals("decimalType should be BOTH",
                ReadOptions.Decimals.BOTH,
                options.getDecimalType());
    }
}
