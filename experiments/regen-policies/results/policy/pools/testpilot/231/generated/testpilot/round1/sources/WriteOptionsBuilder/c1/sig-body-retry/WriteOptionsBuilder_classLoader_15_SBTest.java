package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

public class WriteOptionsBuilder_classLoader_15_SBTest {

    @Test
    public void testClassLoader() {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(mockLoader);
        WriteOptions options = builder.build();

        // Assert: the options contain the same class loader that was set
        ClassLoader actual = options.getClassLoader();   // use the public accessor
        assertSame("The class loader set in the builder should be stored in WriteOptions",
                mockLoader, actual);
    }
}
