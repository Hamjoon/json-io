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

        // Act: invoke the method under test and build the options object
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the decimal type should be set to DOUBLE
        // ReadOptions does not expose a public getter for the decimal type, so we use reflection.
        Field decimalField = ReadOptions.class.getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        ReadOptions.Decimals decimal = (ReadOptions.Decimals) decimalField.get(options);

        assertEquals("floatPointDouble() should configure decimal type to DOUBLE",
                     ReadOptions.Decimals.DOUBLE,
                     decimal);
    }
}
