package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_SBTest {

    @Test
    public void testGetConverter() throws Exception {
        // Create a mock Converter (Resolver.Converter is a nested interface)
        Resolver.Converter mockConverter = Mockito.mock(Resolver.Converter.class);

        Resolver resolver = null;

        // Try to instantiate Resolver via a constructor that accepts a Converter.
        // If such a constructor does not exist, fall back to the no‑arg constructor
        // and inject the mock via reflection.
        try {
            Constructor<Resolver> ctor = Resolver.class.getDeclaredConstructor(Resolver.Converter.class);
            ctor.setAccessible(true);
            resolver = ctor.newInstance(mockConverter);
        } catch (NoSuchMethodException e) {
            // No constructor with Converter – use default constructor and set the field directly.
            resolver = new Resolver();
            Field converterField = Resolver.class.getDeclaredField("converter");
            converterField.setAccessible(true);
            converterField.set(resolver, mockConverter);
        }

        // Verify that getConverter() returns the exact instance we supplied.
        assertSame("Resolver should return the converter that was set", mockConverter, resolver.getConverter());

        // Additionally verify the behaviour when the internal converter is null.
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, null);
        assertNull("Resolver should return null when no converter is set", resolver.getConverter());
    }
}
