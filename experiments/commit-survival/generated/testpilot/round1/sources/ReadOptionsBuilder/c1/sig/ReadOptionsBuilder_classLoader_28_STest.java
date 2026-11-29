package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_28_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {
            // no additional behaviour needed
        };

        // Act: configure the builder with the custom ClassLoader and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.classLoader(customLoader);
        ReadOptions options = builder.build();

        // Assert: the ReadOptions should retain the exact ClassLoader that was supplied
        assertSame("The class loader set in the builder must be returned by the built ReadOptions",
                customLoader, options.getClassLoader());
    }
}
