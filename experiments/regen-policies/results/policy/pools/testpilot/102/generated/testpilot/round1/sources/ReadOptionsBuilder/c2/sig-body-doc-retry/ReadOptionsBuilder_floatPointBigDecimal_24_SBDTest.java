package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BigDecimal handling for floating‑point numbers and build the options
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert: the decimal type must be set to BIG_DECIMAL
        assertEquals(ReadOptions.Decimals.BIG_DECIMAL, options.getDecimalType());
    }
}
