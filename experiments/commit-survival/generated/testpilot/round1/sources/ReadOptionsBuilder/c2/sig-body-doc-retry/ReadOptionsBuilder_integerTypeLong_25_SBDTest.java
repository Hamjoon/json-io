package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SBDTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set integer type to LONG
        builder.integerTypeLong();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the integer type should be LONG
        assertEquals("Integer type should be set to LONG",
                ReadOptions.Integers.LONG, options.getIntegerType());
    }
}
