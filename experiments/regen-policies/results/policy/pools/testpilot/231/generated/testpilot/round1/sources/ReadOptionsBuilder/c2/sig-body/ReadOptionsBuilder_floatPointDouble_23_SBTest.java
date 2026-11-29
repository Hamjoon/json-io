package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBTest {

    @Test
    public void testFloatPointDouble() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable double precision for floating‑point numbers
        builder.floatPointDouble();

        // Build the options object
        ReadOptions options = builder.build();

        // Assert: the decimal type should be set to DOUBLE
        assertEquals("Decimal type should be DOUBLE after calling floatPointDouble()",
                ReadOptions.Decimals.DOUBLE,
                options.getDecimalType());
    }
}
