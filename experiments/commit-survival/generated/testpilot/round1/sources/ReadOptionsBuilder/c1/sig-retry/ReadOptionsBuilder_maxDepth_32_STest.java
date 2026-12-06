package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_32_STest {

    @Test
    public void testMaxDepth() {
        // Verify that a valid maxDepth value is stored correctly in the built ReadOptions
        int expectedDepth = 7;
        ReadOptions options = new ReadOptionsBuilder()
                .maxDepth(expectedDepth)
                .build();
        assertEquals("The maxDepth set in the builder should be reflected in the ReadOptions",
                expectedDepth, options.getMaxDepth());

        // Verify that an illegal (negative) maxDepth causes an IllegalArgumentException
        try {
            new ReadOptionsBuilder()
                    .maxDepth(-1)   // set an illegal value
                    .build();       // the validation occurs during build()
            fail("Expected IllegalArgumentException when maxDepth is negative");
        } catch (IllegalArgumentException ignored) {
            // expected path – test passes
        }
    }
}
