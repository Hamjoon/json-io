package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_13_SDTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a mock ClassLoader
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act – configure the builder with the mock loader
        // The current version of WriteOptionsBuilder does not provide a static builder() method,
        // so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.classLoader(mockLoader);

        // Assert – the builder should be returned for fluent chaining
        assertSame("classLoader should return the same builder instance", builder, returned);

        // Build the WriteOptions instance
        Object writeOptions = builder.build();   // WriteOptions is the concrete type, but we keep it generic

        // Verify that the WriteOptions instance holds the supplied ClassLoader
        try {
            Field classLoaderField = writeOptions.getClass().getDeclaredField("classLoader");
            classLoaderField.setAccessible(true);
            Object storedLoader = classLoaderField.get(writeOptions);
            assertSame("The stored ClassLoader must be the mock supplied to the builder", mockLoader, storedLoader);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access classLoader field via reflection: " + e);
        }
    }
}
