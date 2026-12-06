package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_STest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types
        builder.integerTypeBoth();

        // Assert: the builder now reports the integer type as BOTH
        assertEquals(ReadOptionsBuilder.IntegerType.BOTH, builder.getIntegerType());

        // Build the options and verify that a non‑null ReadOptions instance is produced
        ReadOptions options = builder.build();
        assertNotNull(options);
    }
}
