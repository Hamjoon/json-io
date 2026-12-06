package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SBDTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set integer type to LONG
        builder.integerTypeLong();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the integerType field should be set to LONG
        assertEquals(ReadOptions.Integers.LONG, options.integerType);
    }
}
