package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SBTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.integerTypeLong();

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("integerTypeLong() should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the integer type is set to LONG
        ReadOptions options = builder.build();
        assertEquals("integerType should be set to LONG after calling integerTypeLong()",
                ReadOptions.Integers.LONG, options.getIntegerType());
    }
}
