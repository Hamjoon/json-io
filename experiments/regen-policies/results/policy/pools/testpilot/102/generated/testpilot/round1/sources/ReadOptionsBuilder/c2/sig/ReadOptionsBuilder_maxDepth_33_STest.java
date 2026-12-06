package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_STest {

    @Test
    public void testMaxDepth() {
        // Verify that a positive maxDepth value is stored correctly
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.maxDepth(expectedDepth);
        ReadOptions options = builder.build();
        assertEquals("maxDepth should be set to the provided value", expectedDepth, options.getMaxDepth());

        // Verify that a negative maxDepth causes an IllegalArgumentException
        try {
            new ReadOptionsBuilder().maxDepth(-5).build();
            fail("Expected IllegalArgumentException for negative maxDepth");
        } catch (IllegalArgumentException ignored) {
            // Expected path – the builder should reject negative depths
        }
    }
}
