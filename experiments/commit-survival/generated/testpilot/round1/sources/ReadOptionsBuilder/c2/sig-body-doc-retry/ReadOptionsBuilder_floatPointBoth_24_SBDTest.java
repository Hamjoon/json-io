package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_24_SBDTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.floatPointBoth();

        // Build the ReadOptions instance from the builder
        ReadOptions options = builder.build();

        // Assert: the options object is not null and the decimal type is BOTH
        assertNotNull("ReadOptions instance should not be null", options);
        assertEquals("floatPointBoth() should set decimalType to BOTH",
                ReadOptions.Decimals.BOTH, options.getDecimalType());
    }
}
