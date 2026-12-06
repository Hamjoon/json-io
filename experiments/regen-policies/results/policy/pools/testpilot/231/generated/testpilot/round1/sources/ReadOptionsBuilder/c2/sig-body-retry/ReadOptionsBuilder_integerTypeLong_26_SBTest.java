package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SBTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set integer type to LONG and build the options
        ReadOptions options = builder.integerTypeLong().build();

        // Assert: the integerType field should be LONG
        // The ReadOptions class exposes the configured integer type via the
        // getIntegerType() accessor (the field itself is private).
        assertEquals(ReadOptions.Integers.LONG, options.getIntegerType());
    }
}
