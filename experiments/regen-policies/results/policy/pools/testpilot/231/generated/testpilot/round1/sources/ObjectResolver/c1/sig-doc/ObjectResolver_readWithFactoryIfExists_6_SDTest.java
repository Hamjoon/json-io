package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange: create a fresh ObjectResolver instance (no custom factories registered)
        ObjectResolver resolver = new ObjectResolver();

        // Use a simple object and its type – there is no custom factory for String, so we expect null
        String input = "test string";
        Type inferredType = String.class;

        // Access the protected method via reflection
        Method readWithFactoryIfExists = ObjectResolver.class
                .getDeclaredMethod("readWithFactoryIfExists", Object.class, Type.class);
        readWithFactoryIfExists.setAccessible(true);

        // Act: invoke the method
        Object result = readWithFactoryIfExists.invoke(resolver, input, inferredType);

        // Assert: when no factory is registered the method should return null
        assertNull("Expected null when no custom factory is present", result);
    }
}
