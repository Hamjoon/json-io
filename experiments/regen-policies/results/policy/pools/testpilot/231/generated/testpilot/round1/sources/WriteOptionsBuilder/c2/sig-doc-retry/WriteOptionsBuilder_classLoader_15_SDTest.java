package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_15_SDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: build a WriteOptionsBuilder and set the class loader
        // The current version of WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly and configure it.
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                                          .classLoader(mockLoader);

        // Assert: the internal field "classLoader" of the builder holds the same instance
        Field classLoaderField = WriteOptionsBuilder.class.getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualLoader = classLoaderField.get(builder);

        assertSame("The class loader set via the builder should be stored internally",
                   mockLoader, actualLoader);
    }
}
