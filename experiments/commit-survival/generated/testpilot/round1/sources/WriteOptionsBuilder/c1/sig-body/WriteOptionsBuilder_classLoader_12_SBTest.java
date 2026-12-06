package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@code classLoader(ClassLoader)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_classLoader_12_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(mockLoader);
        // The builder creates a WriteOptions instance via the build() method
        Object writeOptions = builder.build();

        // Assert: the WriteOptions instance should contain the same ClassLoader we supplied
        Field classLoaderField = writeOptions.getClass().getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualLoader = classLoaderField.get(writeOptions);
        assertSame("The class loader set in WriteOptions should be the mock loader", mockLoader, actualLoader);
    }
}
