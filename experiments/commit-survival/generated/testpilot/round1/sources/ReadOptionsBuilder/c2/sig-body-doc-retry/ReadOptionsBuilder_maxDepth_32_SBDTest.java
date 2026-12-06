package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link ReadOptionsBuilder#maxDepth(int)} method.
 */
public class ReadOptionsBuilder_maxDepth_32_SBDTest {

    @Test
    public void testMaxDepth() {
        // Arrange: create a builder and set a specific maxDepth value
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options object
        ReadOptions options = builder.maxDepth(expectedDepth).build();

        // Assert: obtain the maxDepth value from the resulting ReadOptions instance.
        // Prefer a public getter if it exists; otherwise fall back to reflection on the
        // (possibly) private field.
        int actualDepth;
        try {
            // json‑io 4.x+ exposes a public getter for maxDepth
            actualDepth = (int) ReadOptions.class
                    .getMethod("getMaxDepth")
                    .invoke(options);
        } catch (Exception ignored) {
            // If the getter is not present, try to read the private field directly.
            try {
                java.lang.reflect.Field maxDepthField = ReadOptions.class.getDeclaredField("maxDepth");
                maxDepthField.setAccessible(true);
                actualDepth = (int) maxDepthField.get(options);
            } catch (Exception e) {
                throw new AssertionError("Unable to retrieve maxDepth from ReadOptions", e);
            }
        }

        assertEquals(
                "ReadOptions.maxDepth should be set by ReadOptionsBuilder.maxDepth()",
                expectedDepth,
                actualDepth
        );
    }
}
