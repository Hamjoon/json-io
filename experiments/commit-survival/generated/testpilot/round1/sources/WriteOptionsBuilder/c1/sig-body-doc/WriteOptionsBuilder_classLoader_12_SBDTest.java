package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#classLoader(ClassLoader)}.
 */
public class WriteOptionsBuilder_classLoader_12_SBDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(mockLoader);

        // Use reflection to obtain the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Use reflection again to read the classLoader field from the WriteOptions instance
        Field classLoaderField = writeOptions.getClass().getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object storedLoader = classLoaderField.get(writeOptions);

        // Assert: the stored class loader is exactly the mock we supplied
        assertSame("The class loader set on the builder should be stored in the options",
                mockLoader, storedLoader);
    }
}
