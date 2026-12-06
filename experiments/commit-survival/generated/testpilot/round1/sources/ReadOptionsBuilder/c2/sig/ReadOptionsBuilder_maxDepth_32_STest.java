package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Verify that a negative maxDepth causes an IllegalArgumentException
        try {
            new ReadOptionsBuilder().maxDepth(-1);
            fail("Expected IllegalArgumentException when maxDepth is negative");
        } catch (IllegalArgumentException ignored) {
            // Expected path – test passes
        }
    }
}
