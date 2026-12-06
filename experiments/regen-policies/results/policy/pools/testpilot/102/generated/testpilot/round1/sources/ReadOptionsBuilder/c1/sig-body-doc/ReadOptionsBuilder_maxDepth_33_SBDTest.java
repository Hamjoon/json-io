package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#maxDepth(int)}.
 */
public class ReadOptionsBuilder_maxDepth_33_SBDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act
        ReadOptions options = builder.maxDepth(expectedDepth).build();

        // Assert – first try the public accessor, if it exists
        try {
            // Some versions expose a getter; use it if present.
            int actualDepth = (int) options.getClass()
                                          .getMethod("getMaxDepth")
                                          .invoke(options);
            assertEquals("maxDepth should be set via getter", expectedDepth, actualDepth);
        } catch (NoSuchMethodException e) {
            // Fallback to direct field access via reflection
            Field depthField = options.getClass().getDeclaredField("maxDepth");
            depthField.setAccessible(true);
            int actualDepth = (int) depthField.get(options);
            assertEquals("maxDepth should be set via field", expectedDepth, actualDepth);
        }
    }
}
