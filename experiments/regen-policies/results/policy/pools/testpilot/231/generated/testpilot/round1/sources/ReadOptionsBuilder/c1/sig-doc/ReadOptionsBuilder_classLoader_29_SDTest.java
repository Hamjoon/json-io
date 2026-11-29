package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SDTest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.classLoader(mockLoader);

        // Assert: the builder method returns the same builder (fluent API)
        assertSame("classLoader should return the same builder for chaining", builder, returned);

        // Build the ReadOptions and verify the class loader was stored
        ReadOptions options = builder.build();
        assertSame("ReadOptions should contain the custom class loader", mockLoader, options.getClassLoader());
    }
}
