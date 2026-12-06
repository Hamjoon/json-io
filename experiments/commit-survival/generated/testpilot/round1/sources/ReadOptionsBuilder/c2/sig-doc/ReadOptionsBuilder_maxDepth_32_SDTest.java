package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_32_SDTest {

    @Test
    public void testMaxDepth() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific maxDepth and capture the returned builder for chaining verification
        int expectedDepth = 7;
        ReadOptionsBuilder returnedBuilder = builder.maxDepth(expectedDepth);

        // Assert: the builder returns itself to allow method chaining
        assertSame("maxDepth should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Verify that the maxDepth value has been correctly stored in the resulting ReadOptions
        assertEquals("ReadOptions should contain the maxDepth value supplied to the builder",
                expectedDepth, options.getMaxDepth());
    }
}
