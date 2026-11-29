package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_13_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {
            // no additional behavior needed
        };

        // Act: configure the builder with the custom ClassLoader and build the options
        WriteOptions options = WriteOptionsBuilder.builder()
                .classLoader(customLoader)
                .build();

        // Assert: the resulting WriteOptions should expose the same ClassLoader
        assertSame("The class loader set in the builder should be returned by WriteOptions",
                customLoader, options.getClassLoader());
    }
}
