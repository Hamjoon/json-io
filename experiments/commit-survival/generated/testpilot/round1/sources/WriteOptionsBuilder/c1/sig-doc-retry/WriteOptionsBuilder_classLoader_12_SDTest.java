package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_12_SDTest {

    @Test
    public void testClassLoader() {
        // Arrange – create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {
        };

        // Act – obtain a builder, set the class loader and build the options
        // WriteOptionsBuilder does not expose a static builder() method in this version,
        // so we instantiate it directly.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The builder method that sets the class loader is named withClassLoader in the
        // current library version. It returns the same builder instance for fluent use.
        WriteOptionsBuilder returned = builder.withClassLoader(customLoader);
        // Verify the fluent API returns the same builder instance
        assertSame("withClassLoader should return the same builder for chaining", builder, returned);

        // Build the WriteOptions instance (the concrete type is package‑private)
        Object writeOptions = builder.build();

        // Assert – the WriteOptions instance must contain the supplied ClassLoader
        try {
            Field classLoaderField = writeOptions.getClass().getDeclaredField("classLoader");
            classLoaderField.setAccessible(true);
            Object actualLoader = classLoaderField.get(writeOptions);
            assertSame("WriteOptions should hold the ClassLoader supplied to the builder",
                    customLoader, actualLoader);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access classLoader field via reflection: " + e);
        }
    }
}
