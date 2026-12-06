package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code classLoader(ClassLoader)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_classLoader_15_SBTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act – configure the builder with the mock loader and build the options
        WriteOptions options = WriteOptionsBuilder.builder()
                .classLoader(mockLoader)
                .build();

        // Assert – the resulting WriteOptions must contain the same ClassLoader instance
        assertNotNull("WriteOptions should not be null", options);
        assertSame("The class loader set on the builder must be stored in WriteOptions",
                mockLoader, options.getClassLoader());
    }
}
