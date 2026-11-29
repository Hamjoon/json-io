package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_classLoader_29_SBTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a builder and a mock ClassLoader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader
        builder.classLoader(mockClassLoader);

        // Use reflection to reach the internal fields and verify the value was stored
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field converterOptionsField = options.getClass().getDeclaredField("converterOptions");
        converterOptionsField.setAccessible(true);
        Object converterOptions = converterOptionsField.get(options);

        Field classLoaderField = converterOptions.getClass().getDeclaredField("classloader");
        classLoaderField.setAccessible(true);
        Object storedClassLoader = classLoaderField.get(converterOptions);

        assertSame("The classloader set in the builder should be stored in the internal options",
                mockClassLoader, storedClassLoader);

        // Verify that passing a null classloader results in an exception (IllegalArgumentException or NullPointerException)
        try {
            builder.classLoader(null);
            fail("Expected an exception when passing null to classLoader()");
        } catch (RuntimeException e) {
            // The exact exception type depends on Convention.throwIfNull implementation,
            // but it must be a RuntimeException (IllegalArgumentException or NullPointerException)
            assertTrue("Exception message should mention classloader cannot be null",
                    e.getMessage().contains("classloader cannot be null"));
        }
    }
}
