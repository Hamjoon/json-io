package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBDTest {

    @Test
    public void testFloatPointDouble() {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the decimal type should be set to DOUBLE
        assertEquals("decimalType should be set to DOUBLE after calling floatPointDouble()",
                ReadOptions.Decimals.DOUBLE,
                options.getDecimalType());
    }
}
