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

        // Act: enable the float‑point‑as‑double option
        builder.floatPointDouble();
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions reports that the option is enabled
        assertTrue("floatPointDouble() should configure the builder to treat floating‑point numbers as Double",
                options.isFloatPointDouble());
    }
}
