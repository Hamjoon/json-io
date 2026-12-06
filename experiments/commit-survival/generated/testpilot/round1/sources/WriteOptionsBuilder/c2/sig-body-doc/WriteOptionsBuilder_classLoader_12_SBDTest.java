package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_12_SBDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a mock ClassLoader and a fresh builder
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: set the class loader via the builder API
        builder.classLoader(mockLoader);

        // Assert: the internal WriteOptions instance holds the same loader
        // The WriteOptionsBuilder keeps a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class has a private field named "classLoader"
        Field classLoaderField = options.getClass().getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object storedLoader = classLoaderField.get(options);

        assertSame("The class loader set via the builder should be stored in the options",
                mockLoader, storedLoader);
    }
}
