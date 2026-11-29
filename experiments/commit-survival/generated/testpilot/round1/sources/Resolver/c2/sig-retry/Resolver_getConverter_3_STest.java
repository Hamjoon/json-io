package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_STest {

    /**
     * A minimal concrete implementation of the abstract {@link Resolver}
     * that provides no‑op implementations for the abstract methods.
     */
    private static class SimpleResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String name) {
            return null;
        }

        @Override
        public Class<?> resolveClass(ClassLoader loader, String name) {
            return null;
        }
    }

    @Test
    public void testGetConverter() throws Exception {
        // Create a Resolver with the default (no converter) state.
        Resolver resolver = new SimpleResolver();

        // By default the converter should be null.
        assertNull("Converter should be null before any assignment", resolver.getConverter());

        // Create a mock Converter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Use reflection to inject the mock into the private 'converter' field.
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Now getConverter should return the mock we injected.
        assertSame("getConverter should return the injected mock Converter",
                mockConverter, resolver.getConverter());
    }
}
