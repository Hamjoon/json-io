package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_STest {

    @Test
    public void testMaxDepth() {
        // Arrange: create a builder and define a specific max depth
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the max depth and build the ReadOptions instance
        builder.maxDepth(expectedDepth);
        ReadOptions options = builder.build();

        // Assert: the resulting ReadOptions should report the same max depth
        assertEquals("The maxDepth set in the builder should be reflected in the built ReadOptions",
                     expectedDepth, options.getMaxDepth());
    }
}
