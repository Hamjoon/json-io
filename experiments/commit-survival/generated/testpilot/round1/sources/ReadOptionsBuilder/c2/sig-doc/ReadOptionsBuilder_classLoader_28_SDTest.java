package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_28_SDTest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder().classLoader(mockLoader);
        ReadOptions options = builder.build();

        // Assert: the options should retain the same class loader instance
        assertThat("ReadOptions should contain the class loader supplied to the builder",
                options.getClassLoader(), Matchers.sameInstance(mockLoader));
    }
}
