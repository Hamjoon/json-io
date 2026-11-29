package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customClassLoader = new ClassLoader() {
            // no additional behaviour needed
        };

        // Act: configure the builder with the custom ClassLoader and build the options
        ReadOptions options = new ReadOptionsBuilder()
                .classLoader(customClassLoader)
                .build();

        // Assert: the resulting ReadOptions must expose the same ClassLoader instance
        assertSame("The class loader set on the builder should be returned by ReadOptions",
                customClassLoader, options.getClassLoader());
    }
}
