package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_25_SBTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.integerTypeLong();

        // Build the options object
        ReadOptions options = builder.build();

        // Assert: the builder returns itself (fluent API)
        assertSame("integerTypeLong should return the same builder instance", builder, returnedBuilder);

        // Assert: the integer type is set to LONG as defined in ReadOptions.Integers enum
        // The correct accessor in ReadOptions is getIntegers()
        assertEquals("Integer type should be LONG after calling integerTypeLong()",
                ReadOptions.Integers.LONG, options.getIntegers());
    }
}
