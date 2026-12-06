package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_STest {

    @Test
    public void testMaxDepth() {
        // Arrange: create a builder and define a specific max depth
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the max depth and build the ReadOptions instance
        ReadOptions options = builder.maxDepth(7).build();

        // Assert: the resulting ReadOptions should report the same max depth value
        assertEquals("The maxDepth set in the builder should be reflected in the built ReadOptions",
                     7, options.getMaxDepth());
    }
}
