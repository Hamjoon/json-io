package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.IntegerType;   // <-- the enum is a top‑level type, not nested in ReadOptions
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_STest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use both integer types and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the resulting ReadOptions should not be null and must have the integer type set to BOTH
        assertNotNull("ReadOptions should not be null after building", options);
        assertEquals("Integer type should be BOTH when integerTypeBoth() is used",
                IntegerType.BOTH, options.getIntegerType());
    }
}
