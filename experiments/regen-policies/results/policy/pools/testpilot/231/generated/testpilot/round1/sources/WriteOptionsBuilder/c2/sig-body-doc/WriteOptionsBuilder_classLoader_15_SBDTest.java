package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_15_SBDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a builder and a mock ClassLoader
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.classLoader(mockLoader);

        // Assert: the returned builder is the same instance (fluent)
        assertSame("classLoader should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, verify that the 'classLoader' field was set correctly
        Field classLoaderField = options.getClass().getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object storedLoader = classLoaderField.get(options);

        assertSame("The classLoader stored in options must be the mock loader", mockLoader, storedLoader);
    }
}
