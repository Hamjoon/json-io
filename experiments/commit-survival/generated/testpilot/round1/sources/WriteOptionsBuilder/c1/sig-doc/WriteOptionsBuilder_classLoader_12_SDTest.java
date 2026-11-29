package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        WriteOptionsBuilder returned = builder.classLoader(customLoader);
        // Verify the fluent API returns the same builder instance
        assertSame("classLoader should return the same builder for chaining", builder, returned);

        Object writeOptions = builder.build(); // the concrete type is WriteOptions (package‑private)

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
