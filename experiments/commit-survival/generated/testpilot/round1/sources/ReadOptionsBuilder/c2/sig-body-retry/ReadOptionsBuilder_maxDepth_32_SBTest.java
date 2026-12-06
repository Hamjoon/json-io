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

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Verify the maxDepth value – try to use a public getter if it exists,
        // otherwise fall back to direct field access via reflection.
        int depth;
        try {
            // Look for a public getter named getMaxDepth()
            java.lang.reflect.Method getter = ReadOptions.class.getMethod("getMaxDepth");
            depth = (int) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            // No getter – read the package‑private field directly
            try {
                java.lang.reflect.Field field = ReadOptions.class.getDeclaredField("maxDepth");
                field.setAccessible(true);
                depth = (int) field.get(options);
            } catch (Exception ex) {
                fail("Unable to verify maxDepth value: " + ex);
                return; // unreachable, but keeps compiler happy
            }
        } catch (Exception e) {
            fail("Unexpected exception while invoking getMaxDepth(): " + e);
            return; // unreachable, but keeps compiler happy
        }

        assertEquals("maxDepth should be set to the value supplied to the builder", 7, depth);
    }
}
