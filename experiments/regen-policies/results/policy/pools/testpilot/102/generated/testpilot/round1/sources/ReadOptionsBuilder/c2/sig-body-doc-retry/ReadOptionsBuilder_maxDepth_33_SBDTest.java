package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_SBDTest {

    @Test
    public void testMaxDepth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific maxDepth and capture the returned builder
        int expectedDepth = 7;
        ReadOptionsBuilder returnedBuilder = builder.maxDepth(expectedDepth);

        // Assert: the builder returns itself for fluent chaining
        assertSame("maxDepth should return the same builder instance for chaining", builder, returnedBuilder);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Verify the maxDepth value.
        // First try to read it via a public getter (if it exists) using reflection.
        try {
            java.lang.reflect.Method getter = options.getClass().getMethod("getMaxDepth");
            int actualDepth = (int) getter.invoke(options);
            assertEquals("The maxDepth value should be stored in the built ReadOptions (via getter)",
                         expectedDepth, actualDepth);
        } catch (NoSuchMethodException e) {
            // No getter – fall back to direct field access via reflection.
            try {
                java.lang.reflect.Field field = options.getClass().getDeclaredField("maxDepth");
                field.setAccessible(true);
                int actualDepth = (int) field.get(options);
                assertEquals("The maxDepth value should be stored in the built ReadOptions (via field)",
                             expectedDepth, actualDepth);
            } catch (Exception reflectionEx) {
                fail("Unable to verify maxDepth on ReadOptions: " + reflectionEx);
            }
        } catch (Exception e) {
            // Any other reflection problem (illegal access, invocation target, etc.)
            fail("Unexpected exception while accessing maxDepth: " + e);
        }
    }
}
