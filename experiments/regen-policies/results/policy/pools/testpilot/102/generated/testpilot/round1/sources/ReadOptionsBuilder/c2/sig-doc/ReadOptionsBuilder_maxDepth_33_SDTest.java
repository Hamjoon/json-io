package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_SDTest {

    @Test
    public void testMaxDepth() {
        // Arrange
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – set maxDepth and verify the builder returns itself for chaining
        ReadOptionsBuilder returnedBuilder = builder.maxDepth(expectedDepth);
        assertSame("maxDepth should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions and verify the maxDepth value is stored correctly
        ReadOptions options = builder.build();
        assertEquals("ReadOptions should contain the maxDepth set via the builder",
                     expectedDepth, options.getMaxDepth());
    }
}
