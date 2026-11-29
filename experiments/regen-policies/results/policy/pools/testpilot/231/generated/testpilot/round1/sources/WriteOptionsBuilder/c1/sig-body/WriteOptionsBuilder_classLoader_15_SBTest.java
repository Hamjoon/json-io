package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class WriteOptionsBuilder_classLoader_15_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(mockLoader);
        WriteOptions options = builder.build();

        // Assert: the options contain the same class loader that was set
        Field field = WriteOptions.class.getDeclaredField("classLoader");
        field.setAccessible(true);
        ClassLoader actual = (ClassLoader) field.get(options);
        assertSame("The class loader set in the builder should be stored in WriteOptions",
                mockLoader, actual);
    }
}
