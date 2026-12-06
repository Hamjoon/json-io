package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_SBTest {

    @Test
    public void testMaxDepth() {
        final int expectedDepth = 7;

        // Create a builder and set maxDepth
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.maxDepth(expectedDepth);

        // Verify the fluent API returns the same builder instance
        assertSame("maxDepth should return the same builder for chaining", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Verify that the maxDepth field inside the built options equals the value we set.
        // The field is package‑private, so we access it via reflection.
        try {
            java.lang.reflect.Field maxDepthField = options.getClass().getDeclaredField("maxDepth");
            maxDepthField.setAccessible(true);
            int actualDepth = (int) maxDepthField.get(options);
            assertEquals("The maxDepth value should be stored in the built ReadOptions", expectedDepth, actualDepth);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access maxDepth field on ReadOptions: " + e);
        }
    }
}
