package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BigDecimal handling for floating‑point numbers
        builder.floatPointBigDecimal();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the decimal type is set to BIG_DECIMAL
        assertEquals("decimalType should be BIG_DECIMAL after calling floatPointBigDecimal()",
                ReadOptions.Decimals.BIG_DECIMAL,
                options.getDecimalType());
    }
}
