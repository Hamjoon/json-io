package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#floatPointDouble()}.
 */
public class ReadOptionsBuilder_floatPointDouble_22_SBTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable double‑precision for floating‑point numbers
        builder.floatPointDouble();

        // Build the options object
        Object readOptions = builder.build();   // the concrete type is com.cedarsoftware.io.ReadOptions

        // Use reflection to read the (package‑private) decimalType field
        Field decimalTypeField = readOptions.getClass().getDeclaredField("decimalType");
        decimalTypeField.setAccessible(true);
        Object decimalTypeValue = decimalTypeField.get(readOptions);

        // Assert: the decimal type should be set to ReadOptions.Decimals.DOUBLE
        Class<?> decimalsEnum = Class.forName("com.cedarsoftware.io.ReadOptions$Decimals");
        Object expected = Enum.valueOf((Class<Enum>) decimalsEnum, "DOUBLE");
        assertEquals("floatPointDouble() should set decimalType to DOUBLE", expected, decimalTypeValue);
    }
}
