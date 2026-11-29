package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test that {@link ReadOptionsBuilder#floatPointBigDecimal()} correctly configures the
 * {@link ReadOptions} instance to use {@link ReadOptions.Decimals#BIG_DECIMAL} for floating‑point values.
 */
public class ReadOptionsBuilder_floatPointBigDecimal_24_SBDTest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BigDecimal for floating‑point values and build the options
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert: the internal decimalType must be BIG_DECIMAL.
        // The ReadOptions class does not expose a public accessor, so we use reflection.
        Field decimalField = options.getClass().getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object value = decimalField.get(options);

        assertEquals("decimalType should be BIG_DECIMAL when floatPointBigDecimal() is used",
                     ReadOptions.Decimals.BIG_DECIMAL, value);
    }
}
