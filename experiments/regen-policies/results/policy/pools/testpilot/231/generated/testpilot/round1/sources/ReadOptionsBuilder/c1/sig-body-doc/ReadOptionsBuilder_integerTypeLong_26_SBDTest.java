package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

public class ReadOptionsBuilder_integerTypeLong_26_SBDTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.integerTypeLong();

        // Assert: the builder returns itself (fluent API)
        assertSame("integerTypeLong() should return the same builder instance", builder, returned);

        // Build the options and verify the integer type is set to LONG
        ReadOptions options = builder.build();
        assertEquals("Integer type should be LONG after calling integerTypeLong()",
                ReadOptions.Integers.LONG, options.getIntegerType());
    }
}
