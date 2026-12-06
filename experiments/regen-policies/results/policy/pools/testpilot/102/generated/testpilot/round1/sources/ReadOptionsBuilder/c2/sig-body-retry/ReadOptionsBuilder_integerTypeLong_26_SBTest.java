package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SBTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set integer type to LONG and build the options
        ReadOptions options = builder.integerTypeLong().build();

        // Assert: the integerType field should be LONG
        // Use the public accessor instead of direct field access
        assertEquals("integerType should be LONG after calling integerTypeLong()",
                     ReadOptions.Integers.LONG,
                     options.getIntegerType());
    }
}
