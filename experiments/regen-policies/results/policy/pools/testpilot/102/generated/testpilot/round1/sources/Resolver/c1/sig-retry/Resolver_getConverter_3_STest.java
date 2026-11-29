package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Converter;          // correct import for the library's Converter
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Resolver_getConverter_3_STest {

    @Test
    public void testGetConverter() throws Exception {
        // Create a mock of the abstract Resolver that calls real methods for concrete ones.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // By default the converter should be null.
        assertNull("Converter should be null before it is set", resolver.getConverter());

        // Create a mock Converter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Try to set the converter via a public setter if it exists.
        // If the setter does not exist, fall back to direct field injection via reflection.
        try {
            Method setter = Resolver.class.getMethod("setConverter", Converter.class);
            setter.invoke(resolver, mockConverter);
        } catch (NoSuchMethodException ignored) {
            // No public setter – set the private field directly.
            Field field = Resolver.class.getDeclaredField("converter");
            field.setAccessible(true);
            field.set(resolver, mockConverter);
        }

        // After setting, getConverter() must return the same instance we supplied.
        assertSame("Resolver should return the converter that was set",
                   mockConverter, resolver.getConverter());
    }
}
