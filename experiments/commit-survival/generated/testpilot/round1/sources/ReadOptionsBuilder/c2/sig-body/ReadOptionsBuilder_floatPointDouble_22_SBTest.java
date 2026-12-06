package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointDouble_22_SBTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable double precision for floating‑point numbers
        builder.floatPointDouble();

        // Build the options object
        ReadOptions options = builder.build();

        // Assert: the internal decimal type must be DOUBLE.
        // Prefer a public accessor if it exists; otherwise fall back to reflection.
        try {
            // If a getter is present, use it.
            assertEquals(ReadOptions.Decimals.DOUBLE, options.getDecimalType());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No public getter – inspect the private field directly.
            Field decimalField = options.getClass().getDeclaredField("decimalType");
            decimalField.setAccessible(true);
            Object value = decimalField.get(options);
            assertEquals(ReadOptions.Decimals.DOUBLE, value);
        }
    }
}
