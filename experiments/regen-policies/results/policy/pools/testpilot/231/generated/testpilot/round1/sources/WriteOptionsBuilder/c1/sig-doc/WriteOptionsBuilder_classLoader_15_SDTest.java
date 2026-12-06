package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_classLoader_15_SDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a builder and a mock ClassLoader
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);

        // Act: set the class loader on the builder
        builder.classLoader(mockLoader);

        // Assert: the private field "classLoader" inside the builder should now reference the mock
        Field field = WriteOptionsBuilder.class.getDeclaredField("classLoader");
        field.setAccessible(true);
        Object actual = field.get(builder);
        assertSame("The classLoader set on the builder should be the mock instance", mockLoader, actual);
    }
}
