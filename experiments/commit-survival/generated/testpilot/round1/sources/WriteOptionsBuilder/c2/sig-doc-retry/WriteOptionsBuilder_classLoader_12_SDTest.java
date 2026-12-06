package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_12_SDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange – create a distinct ClassLoader instance
        ClassLoader parent = WriteOptionsBuilder.class.getClassLoader();
        ClassLoader customLoader = new ClassLoader(parent) {};

        // Act – set the class loader on a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.classLoader(customLoader);

        // Assert – the method returns the same builder (fluent API)
        assertSame("classLoader should return the same builder instance", builder, returned);

        // Build the WriteOptions instance and verify the class loader was stored correctly
        WriteOptions options = builder.build();

        // The WriteOptions class holds the actual classLoader field
        Field field = WriteOptions.class.getDeclaredField("classLoader");
        field.setAccessible(true);
        Object actual = field.get(options);
        assertSame("The WriteOptions's classLoader field should be the custom loader", customLoader, actual);
    }
}
