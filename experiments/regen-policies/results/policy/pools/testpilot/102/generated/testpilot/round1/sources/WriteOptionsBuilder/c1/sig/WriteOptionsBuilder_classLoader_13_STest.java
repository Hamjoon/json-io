package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#classLoader(ClassLoader)}.
 */
public class WriteOptionsBuilder_classLoader_13_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(mockLoader);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions should expose the same ClassLoader
        assertSame("The class loader set on the builder should be returned by WriteOptions",
                mockLoader, options.getClassLoader());
    }
}
