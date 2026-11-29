package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SDTest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader and a fresh builder
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the class loader
        ReadOptionsBuilder returned = builder.classLoader(mockLoader);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("classLoader(...) should return the same builder instance", builder, returned);

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert 2: the resulting ReadOptions contains the supplied class loader
        assertSame("The ReadOptions should contain the mock class loader", mockLoader, options.getClassLoader());
    }
}
