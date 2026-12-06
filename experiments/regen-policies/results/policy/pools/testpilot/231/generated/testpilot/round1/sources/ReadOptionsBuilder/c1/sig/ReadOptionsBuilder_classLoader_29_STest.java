package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_STest {

    @Test
    public void testClassLoader() {
        // Arrange – create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act – configure the builder with the mock and build the options
        ReadOptions options = new ReadOptionsBuilder()
                .classLoader(mockLoader)
                .build();

        // Assert – the resulting ReadOptions must contain the same ClassLoader instance
        assertNotNull("ReadOptions should not be null", options);
        assertSame("ClassLoader set on builder should be returned by ReadOptions",
                mockLoader, options.getClassLoader());
    }
}
