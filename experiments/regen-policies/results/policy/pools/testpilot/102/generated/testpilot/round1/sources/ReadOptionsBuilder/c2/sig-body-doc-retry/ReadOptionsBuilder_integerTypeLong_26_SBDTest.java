package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SBDTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.integerTypeLong();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the integer type should be set to LONG
        // In the current version of ReadOptions the integer type is exposed as a public field,
        // not via a getter method.
        assertEquals(ReadOptions.Integers.LONG, options.integerType);
    }
}
