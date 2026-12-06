package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.IntegerType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_STest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types and then build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions must report IntegerType.BOTH
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Integer type should be BOTH after calling integerTypeBoth()",
                IntegerType.BOTH, options.getIntegerType());
    }
}
