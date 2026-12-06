package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link WriteOptionsBuilder#classLoader(ClassLoader)}.
 */
public class WriteOptionsBuilder_classLoader_13_SDTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {};

        // Act – configure the builder with the custom loader and build the options
        WriteOptions options = WriteOptionsBuilder.builder()
                .classLoader(customLoader)
                .build();

        // Assert – the resulting WriteOptions must contain the same ClassLoader instance
        assertSame("WriteOptions should retain the ClassLoader supplied to the builder",
                customLoader, options.getClassLoader());
    }
}
