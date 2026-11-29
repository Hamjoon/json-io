package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReadOptionsBuilder#maxDepth(int)}.
 */
public class ReadOptionsBuilder_maxDepth_32_SDTest {

    @Test
    public void testMaxDepth() throws Exception {
        // Arrange: create a builder and set a specific maxDepth
        int expectedDepth = 7;
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.maxDepth(expectedDepth);

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the maxDepth value is stored correctly.
        // Prefer the public getter if it exists; otherwise fall back to reflection on the field.
        int actualDepth;
        try {
            Method getter = options.getClass().getMethod("getMaxDepth");
            actualDepth = (int) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            // No public getter – access the private field directly
            Field field = options.getClass().getDeclaredField("maxDepth");
            field.setAccessible(true);
            actualDepth = (int) field.get(options);
        }

        assertEquals("ReadOptions should contain the maxDepth set via the builder",
                     expectedDepth, actualDepth);
    }
}
