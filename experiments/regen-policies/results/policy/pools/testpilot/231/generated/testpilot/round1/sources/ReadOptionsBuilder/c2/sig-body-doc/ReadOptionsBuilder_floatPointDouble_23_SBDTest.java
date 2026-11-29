package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBDTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.floatPointDouble();

        // Build the resulting ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal decimalType must be set to DOUBLE
        // Use reflection to avoid depending on a public accessor
        Field decimalField = options.getClass().getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalValue = decimalField.get(options);

        assertEquals("floatPointDouble() should set decimal type to DOUBLE",
                ReadOptions.Decimals.DOUBLE, decimalValue);
    }
}
