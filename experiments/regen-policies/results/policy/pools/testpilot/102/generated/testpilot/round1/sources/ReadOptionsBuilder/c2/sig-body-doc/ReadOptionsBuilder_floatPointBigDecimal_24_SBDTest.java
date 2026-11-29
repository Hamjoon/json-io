package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBDTest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable BigDecimal handling for floating‑point numbers and build the options
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert: the internal decimalType field must be set to BIG_DECIMAL
        Field decimalField = ReadOptions.class.getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalValue = decimalField.get(options);

        assertEquals(ReadOptions.Decimals.BIG_DECIMAL, decimalValue);
    }
}
