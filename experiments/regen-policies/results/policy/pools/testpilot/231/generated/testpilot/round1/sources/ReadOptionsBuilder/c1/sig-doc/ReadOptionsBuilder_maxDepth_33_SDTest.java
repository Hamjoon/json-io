package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code maxDepth(int)} method of {@link ReadOptionsBuilder}.
 */
public class ReadOptionsBuilder_maxDepth_33_SDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange: choose a depth value that is easy to verify
        final int expectedDepth = 7;

        // Act: configure the builder and build the ReadOptions instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.maxDepth(expectedDepth);
        ReadOptions options = builder.build();

        // Assert: the built ReadOptions must contain the same maxDepth value.
        // The ReadOptions class does not expose a public getter for maxDepth,
        // so we obtain the value via reflection.
        assertNotNull("ReadOptions should not be null", options);
        Field depthField = options.getClass().getDeclaredField("maxDepth");
        depthField.setAccessible(true);
        int actualDepth = (int) depthField.get(options);
        assertEquals("The maxDepth set in the builder should be reflected in the built options",
                     expectedDepth, actualDepth);
    }
}
