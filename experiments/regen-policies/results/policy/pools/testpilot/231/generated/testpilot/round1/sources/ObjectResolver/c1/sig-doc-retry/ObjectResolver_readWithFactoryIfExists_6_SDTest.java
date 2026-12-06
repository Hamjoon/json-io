package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange: create a fresh ObjectResolver instance (no custom factories registered)
        // The ObjectResolver constructor requires a ReadOptions, ReferenceTracker, and Converter.
        // We provide default instances of each.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Use a simple object and its type – there is no custom factory for String,
        // so we expect the method to return null.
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
