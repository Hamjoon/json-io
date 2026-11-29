package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_STest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions must report the integer type as BOTH
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Integer type should be BOTH after calling integerTypeBoth()",
                ReadOptions.IntegerType.BOTH, options.getIntegerType());
    }
}
