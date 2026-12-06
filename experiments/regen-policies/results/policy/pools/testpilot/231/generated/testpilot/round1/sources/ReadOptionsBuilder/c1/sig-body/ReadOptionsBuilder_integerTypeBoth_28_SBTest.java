package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SBTest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the integer type to BOTH and build the options object
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the integerType field should be set to ReadOptions.Integers.BOTH
        assertEquals(ReadOptions.Integers.BOTH, options.integerType);
    }
}
