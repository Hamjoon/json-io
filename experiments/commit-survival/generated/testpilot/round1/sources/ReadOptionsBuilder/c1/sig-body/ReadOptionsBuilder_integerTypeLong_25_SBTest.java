package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SBTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use LONG for integer values
        builder.integerTypeLong();
        ReadOptions options = builder.build();

        // Assert: the integer type should be set to LONG
        assertEquals("Integer type should be LONG after calling integerTypeLong()",
                ReadOptions.Integers.LONG, options.integerType);
    }
}
