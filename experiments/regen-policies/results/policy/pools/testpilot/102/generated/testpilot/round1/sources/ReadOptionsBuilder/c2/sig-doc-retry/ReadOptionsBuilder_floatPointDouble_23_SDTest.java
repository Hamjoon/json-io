package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SDTest {

    @Test
    public void testFloatPointDouble() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.floatPointDouble();

        // Build the options object to inspect the configured flag
        ReadOptions options = builder.build();

        // Assert: the float‑point‑as‑double flag must be true
        // The ReadOptions class exposes this flag via the isFloatPointDouble() getter.
        assertTrue("floatPointDouble() should enable double handling for floating‑point values",
                options.isFloatPointDouble());
    }
}
