package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Injector;
import com.cedarsoftware.util.io.Injector.Factory;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.ReferenceTracker;
import com.cedarsoftware.util.io.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    // simple POJO used for the test
    public static class MyClass {
        // no fields needed
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create mocks for Injector and its Factory
        // -----------------------------------------------------------------
        Injector mockInjector = mock(Injector.class);
        @SuppressWarnings("unchecked")
        Factory<Object> mockFactory = (Factory<Object>) mock(Factory.class);

        // When the factory is asked to read the raw value "raw-data" for MyClass,
        // it should return a new MyClass instance.
        MyClass expectedInstance = new MyClass();
        when(mockFactory.read("raw-data", MyClass.class)).thenReturn(expectedInstance);

        // The injector should return the mock factory for MyClass, and null for any other type.
        when(mockInjector.getFactory(MyClass.class)).thenReturn(mockFactory);
        when(mockInjector.getFactory(Object.class)).thenReturn(null);

        // -----------------------------------------------------------------
        // Create an ObjectResolver and inject the mocked Injector via reflection
        // -----------------------------------------------------------------
        // ObjectResolver requires three collaborators – we can safely mock them.
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = mock(ReferenceTracker.class);
        Converter mockConverter = mock(Converter.class);

        ObjectResolver resolver = new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // ObjectResolver has a private field named "injector"
        Field injectorField = ObjectResolver.class.getDeclaredField("injector");
        injectorField.setAccessible(true);
        injectorField.set(resolver, mockInjector);

        // -----------------------------------------------------------------
        // Use reflection to call the protected readWithFactoryIfExists method
        // -----------------------------------------------------------------
        Method readMethod = ObjectResolver.class.getDeclaredMethod(
                "readWithFactoryIfExists", Object.class, Type.class);
        readMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // Act – case 1: a factory exists for MyClass
        // -----------------------------------------------------------------
        Object resultWithFactory = readMethod.invoke(resolver, "raw-data", MyClass.class);

        // -----------------------------------------------------------------
        // Assert – the result should be the instance returned by the mock factory
        // -----------------------------------------------------------------
        assertSame(
                "When a factory exists, the returned object must be the one produced by the factory",
                expectedInstance, resultWithFactory);
        verify(mockFactory, times(1)).read("raw-data", MyClass.class);
        verify(mockInjector, times(1)).getFactory(MyClass.class);

        // -----------------------------------------------------------------
        // Act – case 2: no factory exists for Object.class (or any other type)
        // -----------------------------------------------------------------
        Object resultWithoutFactory = readMethod.invoke(resolver, "raw-data", Object.class);

        // -----------------------------------------------------------------
        // Assert – the result should be null when no factory is found
        // -----------------------------------------------------------------
        assertNull(
                "When no factory exists for the given type, the method must return null",
                resultWithoutFactory);
        verify(mockInjector, times(1)).getFactory(Object.class);
    }
}
