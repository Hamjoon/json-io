package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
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

        // Use reflection to verify that the internal field was set correctly
        Field field = ReadOptionsBuilder.class.getDeclaredField("classLoader");
        field.setAccessible(true);
        Object actualLoader = field.get(builder);

        assertSame("The internal classLoader field should be the custom loader supplied",
                customLoader, actualLoader);
    }
}
