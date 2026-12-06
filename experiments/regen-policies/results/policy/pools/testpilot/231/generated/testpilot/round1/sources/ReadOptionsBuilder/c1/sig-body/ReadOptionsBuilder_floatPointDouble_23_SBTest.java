package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptions.Decimals;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointDouble_23_SBTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable double precision for floating‑point numbers
        builder.floatPointDouble();

        // Build the options instance
        ReadOptions options = builder.build();

        // Use reflection to read the (package‑private) decimalType field
        Field decimalField = ReadOptions.class.getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object actual = decimalField.get(options);

        // Assert: the decimal type should be set to DOUBLE
        assertEquals("floatPointDouble() should set decimalType to DOUBLE",
                     Decimals.DOUBLE, actual);
    }
}
