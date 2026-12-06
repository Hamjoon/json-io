package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_12_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {
            // no additional behavior needed
        };

        // Act: build WriteOptions using the builder and set the custom class loader
        WriteOptions options = WriteOptionsBuilder.builder()
                .classLoader(customLoader)
                .build();

        // Assert: the WriteOptions should retain the exact ClassLoader we supplied
        assertNotNull("WriteOptions should not be null", options);
        assertSame("The class loader set via the builder must be returned by WriteOptions",
                customLoader, options.getClassLoader());
    }
}
