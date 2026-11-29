package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Resolver_getConverter_3_SBTest {

    @Test
    public void testGetConverter() throws Exception {
        // Create a Resolver instance using Mockito so the real constructor runs
        Resolver resolver = Mockito.mock(
                Resolver.class,
                Mockito.withSettings()
                        .useConstructor()
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        // Load the (possibly non‑public) inner Converter class via reflection
        Class<?> converterClass = Class.forName("com.cedarsoftware.io.Resolver$Converter");

        // Create a mock of the Converter type
        Object mockConverter = Mockito.mock(converterClass);

        // Inject the mock into the private 'converter' field via reflection
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Verify that getConverter returns the injected mock
        assertSame(
                "Resolver#getConverter should return the injected converter",
                mockConverter,
                resolver.getConverter()
        );

        // Also verify that a freshly‑constructed Resolver provides a non‑null default converter
        Resolver defaultResolver = Mockito.mock(
                Resolver.class,
                Mockito.withSettings()
                        .useConstructor()
                        .defaultAnswer(Mockito.CALLS_REAL_METHODS));

        assertNotNull(
                "Resolver#getConverter should never return null for a default instance",
                defaultResolver.getConverter()
        );
    }
}
