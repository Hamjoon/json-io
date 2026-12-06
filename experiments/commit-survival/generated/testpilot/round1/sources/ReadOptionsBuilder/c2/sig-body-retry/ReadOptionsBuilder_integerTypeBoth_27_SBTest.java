package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_SBTest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the integerType field should be set to ReadOptions.Integers.BOTH
        // Use the public accessor provided by ReadOptions to retrieve the setting.
        assertEquals(ReadOptions.Integers.BOTH, options.getIntegerType());
    }
}
