package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_32_SBTest {

    @Test
    public void testMaxDepth() {
        // Create a new builder and set a specific maxDepth
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.maxDepth(7);
        ReadOptions opts = builder.build();

        // Verify that the maxDepth was stored correctly
        assertEquals("maxDepth should be set to 7", 7, opts.getMaxDepth());

        // Verify that calling maxDepth again overwrites the previous value (builder is mutable)
        builder.maxDepth(3);
        ReadOptions opts2 = builder.build();
        assertEquals("maxDepth should be updated to 3", 3, opts2.getMaxDepth());
    }
}
