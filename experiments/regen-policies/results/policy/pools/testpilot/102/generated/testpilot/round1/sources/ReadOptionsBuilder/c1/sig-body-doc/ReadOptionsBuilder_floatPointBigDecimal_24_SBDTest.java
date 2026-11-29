package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBDTest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BigDecimal for floating‑point values and build the options
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert: the internal decimalType must be BIG_DECIMAL
        // Prefer a public accessor if available; otherwise use reflection.
        try {
            // If a getter exists, use it.
            assertEquals(ReadOptions.Decimals.BIG_DECIMAL, options.getDecimalType());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback to reflection on the private field.
            Field decimalField = options.getClass().getDeclaredField("decimalType");
            decimalField.setAccessible(true);
            Object value = decimalField.get(options);
            assertEquals(ReadOptions.Decimals.BIG_DECIMAL, value);
        }
    }
}
