package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable double precision for floating‑point numbers
        builder.floatPointDouble();

        // Build the options object
        ReadOptions options = builder.build();

        // Assert: the decimal type should be set to DOUBLE
        // The ReadOptions class does not expose a public getter for the decimal type,
        // so we obtain it via reflection.
        Field decimalField = options.getClass().getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        ReadOptions.Decimals decimal = (ReadOptions.Decimals) decimalField.get(options);

        assertEquals("Decimal type should be DOUBLE after calling floatPointDouble()",
                ReadOptions.Decimals.DOUBLE,
                decimal);
    }
}
