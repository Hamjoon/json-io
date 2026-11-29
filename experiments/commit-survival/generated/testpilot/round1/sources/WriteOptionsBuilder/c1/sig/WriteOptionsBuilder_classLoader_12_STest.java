package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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

        // Assert – the internal field 'classLoader' must now hold the supplied loader
        Field field = WriteOptionsBuilder.class.getDeclaredField("classLoader");
        field.setAccessible(true);
        Object actualLoader = field.get(builder);
        assertSame("The builder must store the supplied ClassLoader", customLoader, actualLoader);
    }
}
