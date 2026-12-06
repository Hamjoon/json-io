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

    @Test
    public void testGetConverter() throws Exception {
        // Arrange: create a Resolver mock that calls real methods and a mock Converter
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Use reflection to inject the mock into the private 'converter' field
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Act: retrieve the converter via the public getter
        Converter result = resolver.getConverter();

        // Assert: the getter should return the same instance that was injected
        assertSame(
                "Resolver#getConverter() should return the injected Converter instance",
                mockConverter,
                result
        );
    }
}
