package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_SBDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types and build the options object
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions must have its integerType set to BOTH
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("integerType should be set to BOTH",
                ReadOptions.Integers.BOTH,
                options.getIntegerType());
    }
}
