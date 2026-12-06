package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_15_STest {

    @Test
    public void testClassLoader() {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {};

        // Act: obtain a builder and set the custom class loader
        WriteOptionsBuilder builder = new WriteOptionsBuilder();   // <-- fixed instantiation
        builder.classLoader(customLoader);

        // Assert: the builder's internal field 'classLoader' must reference the same instance
        try {
            Field classLoaderField = WriteOptionsBuilder.class.getDeclaredField("classLoader");
            classLoaderField.setAccessible(true);
            Object actual = classLoaderField.get(builder);
            assertSame(
                "The class loader set via WriteOptionsBuilder#classLoader should be stored internally",
                customLoader,
                actual
            );
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'classLoader' field via reflection: " + e);
        }
    }
}
