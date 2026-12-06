package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_classLoader_13_SBDTest {

    @Test
    public void testClassLoader() {
        // Arrange: create a distinct ClassLoader instance
        ClassLoader customLoader = new ClassLoader() {};

        // Act: set the class loader on the builder and build the options
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.classLoader(customLoader);
        Object writeOptions = builder.build(); // returns an instance of WriteOptions

        // Assert: the WriteOptions instance should hold the same ClassLoader we supplied
        try {
            Field classLoaderField = writeOptions.getClass().getDeclaredField("classLoader");
            classLoaderField.setAccessible(true);
            Object actualLoader = classLoaderField.get(writeOptions);
            assertSame("The class loader set on the builder should be stored in WriteOptions",
                       customLoader, actualLoader);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access classLoader field via reflection: " + e);
        }
    }
}
