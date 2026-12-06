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
        // Arrange: create a concrete Resolver instance (Resolver is abstract)
        Resolver resolver = new Resolver() {
            // no additional behaviour needed for this test
        };

        // Verify the default state (no converter set)
        assertNull("Converter should be null before it is set", resolver.getConverter());

        // Load the Converter class via reflection (it may not be on the compile‑time classpath)
        Class<?> converterClass = Class.forName("com.cedarsoftware.io.Converter");

        // Create a Mockito mock of the Converter class
        Object mockConverter = Mockito.mock(converterClass);

        // Use reflection to inject the mock into the private 'converter' field
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Act: retrieve the converter via the public getter
        Object retrieved = resolver.getConverter();

        // Assert: the retrieved instance is exactly the one we injected
        assertSame("getConverter should return the converter that was set", mockConverter, retrieved);
    }
}
