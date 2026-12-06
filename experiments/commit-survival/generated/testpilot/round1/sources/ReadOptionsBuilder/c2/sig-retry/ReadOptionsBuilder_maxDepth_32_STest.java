package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_32_STest {

    @Test
    public void testMaxDepth() {
        // Verify that a positive maxDepth value is stored correctly
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.maxDepth(expectedDepth);
        ReadOptions options = builder.build();
        assertEquals("The maxDepth set via the builder should be reflected in the built ReadOptions",
                     expectedDepth, options.getMaxDepth());

        // Verify that a non‑positive maxDepth does not cause an exception but falls back to the default
        // (the library treats values <= 0 as “unlimited”, i.e. Integer.MAX_VALUE)
        ReadOptions defaultDepthOptions = new ReadOptionsBuilder()
                .maxDepth(-1)          // negative value – should be ignored / normalized
                .build();

        assertEquals("A non‑positive maxDepth should resolve to the default unlimited depth",
                     Integer.MAX_VALUE, defaultDepthOptions.getMaxDepth());
    }
}
