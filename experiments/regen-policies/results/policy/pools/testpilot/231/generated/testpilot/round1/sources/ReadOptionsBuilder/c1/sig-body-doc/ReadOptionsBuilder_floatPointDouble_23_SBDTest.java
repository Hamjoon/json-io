package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBDTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the internal decimalType field must be set to DOUBLE
        Field decimalTypeField = ReadOptions.class.getDeclaredField("decimalType");
        decimalTypeField.setAccessible(true);
        Object decimalTypeValue = decimalTypeField.get(options);

        // The enum constant is ReadOptions.Decimals.DOUBLE
        assertEquals("decimalType should be set to DOUBLE after calling floatPointDouble()",
                ReadOptions.Decimals.DOUBLE, decimalTypeValue);
    }
}
