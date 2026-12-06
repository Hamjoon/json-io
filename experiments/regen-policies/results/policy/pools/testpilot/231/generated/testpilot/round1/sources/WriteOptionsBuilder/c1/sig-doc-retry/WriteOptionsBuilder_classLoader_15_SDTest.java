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

        // Assert: the private field "classLoader" is stored inside the builder's internal WriteOptions instance
        // 1. Obtain the internal WriteOptions object from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // 2. From that WriteOptions object, obtain the "classLoader" field
        Field classLoaderField = writeOptions.getClass().getDeclaredField("classLoader");
        classLoaderField.setAccessible(true);
        Object actual = classLoaderField.get(writeOptions);

        // 3. Verify that the stored class loader is the mock we supplied
        assertSame("The classLoader set on the builder should be the mock instance", mockLoader, actual);
    }
}
