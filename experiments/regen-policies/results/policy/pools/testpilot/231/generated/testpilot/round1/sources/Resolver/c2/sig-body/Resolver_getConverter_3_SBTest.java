package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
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
        // Arrange: create a Resolver instance and a mock Converter
        Resolver resolver = new Resolver();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Verify the default state (no converter set)
        assertNull("Converter should be null before it is set", resolver.getConverter());

        // Use reflection to inject the mock into the private 'converter' field
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Act: retrieve the converter via the public getter
        Converter retrieved = resolver.getConverter();

        // Assert: the retrieved instance is exactly the one we injected
        assertSame("getConverter should return the converter that was set", mockConverter, retrieved);
    }
}
