package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_SBTest {

    @Test
    public void testGetConverter() throws Exception {
        // Arrange: create a mock of the abstract Resolver that calls real methods
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Create a mock Converter (the Converter type is a static inner type of Resolver)
        Resolver.Converter mockConverter = Mockito.mock(Resolver.Converter.class);

        // Use reflection to inject the mock into the private 'converter' field
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Act: retrieve the converter via the public getter
        Resolver.Converter result = resolver.getConverter();

        // Assert: the getter returns the same instance that was injected
        assertSame("Resolver#getConverter() should return the injected Converter instance",
                mockConverter, result);
    }
}
