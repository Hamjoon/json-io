package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ReadOptionsBuilder_integerTypeLong_26_SBTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the integer type to LONG and build the options
        ReadOptions options = builder.integerTypeLong().build();

        // Assert: the integer type should be LONG
        assertEquals(ReadOptions.Integers.LONG, options.getIntegerType());
    }
}
