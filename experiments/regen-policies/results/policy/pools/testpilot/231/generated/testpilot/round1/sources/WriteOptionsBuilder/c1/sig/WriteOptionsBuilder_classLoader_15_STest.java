package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#classLoader(ClassLoader)}.
 */
public class WriteOptionsBuilder_classLoader_15_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: configure the builder with the mock loader and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder().classLoader(mockLoader);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions should retain the supplied ClassLoader
        assertThat("WriteOptions should contain the ClassLoader supplied to the builder",
                options.getClassLoader(), Matchers.sameInstance(mockLoader));
    }
}
