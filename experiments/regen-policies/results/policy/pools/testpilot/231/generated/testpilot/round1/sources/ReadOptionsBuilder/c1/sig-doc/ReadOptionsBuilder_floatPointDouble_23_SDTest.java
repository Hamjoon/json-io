package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SDTest {

    @Test
    public void testFloatPointDouble() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the resulting ReadOptions must have the flag set to true
        assertTrue("floatPointDouble() should enable double handling for floating‑point values",
                options.isFloatPointDouble());
    }
}
