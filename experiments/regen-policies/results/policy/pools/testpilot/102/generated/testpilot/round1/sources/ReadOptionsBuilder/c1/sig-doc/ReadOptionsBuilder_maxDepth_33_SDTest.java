package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#maxDepth(int)}.
 */
public class ReadOptionsBuilder_maxDepth_33_SDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific maxDepth and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.maxDepth(7);

        // Assert: the returned builder is the same instance (fluent chaining)
        assertSame("maxDepth should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions object
        ReadOptions options = builder.build();

        // Use reflection to read the private 'maxDepth' field from ReadOptions
        Field maxDepthField = ReadOptions.class.getDeclaredField("maxDepth");
        maxDepthField.setAccessible(true);
        int actualMaxDepth = (int) maxDepthField.get(options);

        // Verify that the maxDepth value was correctly stored
        assertEquals("ReadOptions should contain the maxDepth value set via the builder", 7, actualMaxDepth);
    }
}
