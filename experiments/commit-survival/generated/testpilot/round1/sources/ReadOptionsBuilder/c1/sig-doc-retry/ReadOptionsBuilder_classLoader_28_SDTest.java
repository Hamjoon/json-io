package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_classLoader_28_SDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {};

        // Act: set the class loader via the builder and capture the returned builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.classLoader(customLoader);

        // Assert: the builder returns itself for fluent chaining
        assertSame("classLoader should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions instance and verify that the internal classLoader field was set correctly
        ReadOptions options = builder.build();

        // The field that stores the class loader lives in ReadOptions, not in the builder
        Field field = ReadOptions.class.getDeclaredField("classLoader");
        field.setAccessible(true);
        Object actualLoader = field.get(options);

        assertSame("The internal classLoader field should be the custom loader supplied",
                customLoader, actualLoader);
    }
}
