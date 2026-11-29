package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_maxDepth_33_STest {

    @Test
    public void testMaxDepth() {
        final int expectedDepth = 7;

        // Create a builder and set the maxDepth
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedBuilder = builder.maxDepth(expectedDepth);

        // Verify fluent API – the same builder instance is returned
        assertSame("maxDepth should return the same builder for chaining", builder, returnedBuilder);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Verify that the maxDepth value was stored correctly.
        // Prefer a public getter if it exists; otherwise fall back to reflection.
        try {
            // Try the conventional getter first
            java.lang.reflect.Method getter = options.getClass().getMethod("getMaxDepth");
            Object value = getter.invoke(options);
            assertEquals("maxDepth should be set to the expected value", expectedDepth,
                    ((Number) value).intValue());
        } catch (NoSuchMethodException nsme) {
            // No getter – inspect the private field directly
            try {
                java.lang.reflect.Field field = options.getClass().getDeclaredField("maxDepth");
                field.setAccessible(true);
                int actualDepth = field.getInt(options);
                assertEquals("maxDepth field should contain the expected value", expectedDepth, actualDepth);
            } catch (Exception e) {
                fail("Unable to verify maxDepth via reflection: " + e);
            }
        } catch (Exception e) {
            fail("Exception while invoking getMaxDepth: " + e);
        }
    }
}
