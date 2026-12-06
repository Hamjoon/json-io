package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_SBTest {

    @Test
    public void testMaxDepth() {
        final int expectedDepth = 7;

        // Create a builder and set maxDepth
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.maxDepth(expectedDepth);

        // Verify the builder returns itself for fluent chaining
        assertSame("maxDepth should return the same builder instance", builder, returned);

        // Build the options object
        Object options = builder.build();   // the concrete type is ReadOptions

        // Use reflection to read the private maxDepth field from the built options
        try {
            java.lang.reflect.Field maxDepthField = options.getClass().getDeclaredField("maxDepth");
            maxDepthField.setAccessible(true);
            int actualDepth = (int) maxDepthField.get(options);
            assertEquals("The maxDepth value should be stored in the built options", expectedDepth, actualDepth);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access maxDepth field via reflection: " + e);
        }
    }
}
