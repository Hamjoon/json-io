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

        // Build the ReadOptions instance and verify the maxDepth field/value
        ReadOptions options = builder.build();

        // The ReadOptions class exposes the configured maxDepth via a getter.
        // If a getter is not present, fall back to direct field access via reflection.
        try {
            // Prefer a public getter if it exists
            int actualDepth = options.getMaxDepth();
            assertEquals("The maxDepth value should be stored in the built ReadOptions", expectedDepth, actualDepth);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: use reflection to read the private field
            try {
                java.lang.reflect.Field field = options.getClass().getDeclaredField("maxDepth");
                field.setAccessible(true);
                int actualDepth = (int) field.get(options);
                assertEquals("The maxDepth value should be stored in the built ReadOptions (via reflection)", expectedDepth, actualDepth);
            } catch (Exception reflectionEx) {
                fail("Unable to verify maxDepth on ReadOptions: " + reflectionEx);
            }
        }
    }
}
