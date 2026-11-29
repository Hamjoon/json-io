package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SDTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to treat integers as Longs
        builder.integerTypeLong();

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the integer type stored in the options must be Long.class
        assertEquals("integerTypeLong() should configure the integer type to Long",
                     Long.class, options.getIntegerType());
    }
}
