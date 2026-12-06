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

        // Act: configure the builder with the mock loader and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder().classLoader(mockLoader);
        ReadOptions options = builder.build();

        // Assert: the options should retain the supplied ClassLoader
        assertNotNull("ReadOptions should not be null", options);
        assertSame("ClassLoader set on builder must be returned by options",
                mockLoader, options.getClassLoader());
    }
}
