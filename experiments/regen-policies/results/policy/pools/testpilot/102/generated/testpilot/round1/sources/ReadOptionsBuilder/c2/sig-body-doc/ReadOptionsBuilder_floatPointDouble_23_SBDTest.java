package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBDTest {

    @Test
    public void testFloatPointDouble() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options object
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the decimal type should be set to DOUBLE
        assertEquals("floatPointDouble() should configure decimal type to DOUBLE",
                     ReadOptions.Decimals.DOUBLE,
                     options.getDecimalType());
    }
}
