package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SBTest {

    @Test
    public void testFloatPointBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable both float point handling and build the options
        ReadOptions options = builder.floatPointBoth().build();

        // Assert: the decimal type should be set to BOTH
        assertEquals("floatPointBoth() should set decimalType to BOTH",
                ReadOptions.Decimals.BOTH, options.getDecimalType());
    }
}
