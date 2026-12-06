package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#classLoader(ClassLoader)}.
 */
public class ReadOptionsBuilder_classLoader_29_SDTest {

    @Test
    public void testClassLoader() throws Exception {
        // Arrange: create a mock ClassLoader and a fresh builder
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the class loader
        ReadOptionsBuilder returned = builder.classLoader(mockLoader);

        // Assert 1: the method returns the same builder (fluent API)
        assertSame("classLoader(...) should return the same builder instance", builder, returned);

        // Assert 2: the internal field 'classLoader' is set to the supplied loader
        Field field = ReadOptionsBuilder.class.getDeclaredField("classLoader");
        field.setAccessible(true);
        Object actualLoader = field.get(builder);
        assertSame("The internal classLoader field should be the mock loader", mockLoader, actualLoader);
    }
}
