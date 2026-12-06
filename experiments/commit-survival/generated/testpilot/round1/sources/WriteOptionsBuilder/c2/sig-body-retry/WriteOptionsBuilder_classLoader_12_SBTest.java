package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link WriteOptionsBuilder#classLoader(ClassLoader)}.
 */
public class WriteOptionsBuilder_classLoader_12_SBTest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader to pass to the builder
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: configure the builder with the mock loader and build the options
        WriteOptions options = new WriteOptionsBuilder()
                                   .classLoader(mockLoader)
                                   .build();

        // Assert: the resulting WriteOptions should contain the same ClassLoader instance
        assertSame("The classLoader set in the builder should be stored in WriteOptions",
                   mockLoader, options.getClassLoader());
    }
}
