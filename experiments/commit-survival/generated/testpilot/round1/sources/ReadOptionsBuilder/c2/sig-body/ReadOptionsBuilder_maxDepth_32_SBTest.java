package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_32_SBTest {

    @Test
    public void testMaxDepth() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set a specific maxDepth and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.maxDepth(7);

        // Assert: the builder should be returned (fluent API)
        assertSame("maxDepth should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions instance and verify the maxDepth field/value
        ReadOptions options = builder.build();

        // The maxDepth field is package‑private in ReadOptions, but it is exposed via a public getter.
        // If a getter does not exist, we fall back to direct field access via reflection.
        try {
            // Prefer a getter if present
            int depth = options.getMaxDepth();
            assertEquals("maxDepth should be set to the value supplied to the builder", 7, depth);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No getter – use reflection to read the field directly
            try {
                java.lang.reflect.Field f = ReadOptions.class.getDeclaredField("maxDepth");
                f.setAccessible(true);
                int depth = (int) f.get(options);
                assertEquals("maxDepth should be set to the value supplied to the builder", 7, depth);
            } catch (Exception ex) {
                fail("Unable to verify maxDepth value: " + ex);
            }
        }
    }
}
