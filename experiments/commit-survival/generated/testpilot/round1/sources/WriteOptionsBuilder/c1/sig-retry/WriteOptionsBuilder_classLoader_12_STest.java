package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_12_STest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange – create a distinct ClassLoader instance
        URL[] emptyUrls = new URL[0];
        ClassLoader customLoader = new URLClassLoader(emptyUrls, null);

        // Act – invoke the builder method
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.classLoader(customLoader);

        // Assert – the method should return the same builder instance (fluent API)
        assertSame("classLoader should return the same builder instance", builder, returned);

        // Assert – the internal WriteOptions instance must now hold the supplied loader
        // The builder keeps a private WriteOptions field called 'options'.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // The WriteOptions class stores the class loader in a private field named 'classLoader'.
        Field classLoaderField = writeOptions.getClass().getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actualLoader = classLoaderField.get(writeOptions);

        assertSame("The builder must store the supplied ClassLoader", customLoader, actualLoader);
    }
}
