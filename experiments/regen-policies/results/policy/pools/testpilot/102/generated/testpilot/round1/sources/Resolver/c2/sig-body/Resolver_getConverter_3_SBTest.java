package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Resolver_getConverter_3_SBTest {

    @Test
    public void testGetConverter() {
        // Create a Resolver instance using the default constructor.
        Resolver resolver = new Resolver();

        // By default the internal converter field should be null.
        assertNull("Converter should be null before it is set", resolver.getConverter());

        // Create a mock Converter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Use reflection to inject the mock into the private 'converter' field.
        try {
            Field converterField = Resolver.class.getDeclaredField("converter");
            converterField.setAccessible(true);
            converterField.set(resolver, mockConverter);
        } catch (Exception e) {
            fail("Failed to set mock converter via reflection: " + e);
        }

        // Verify that getConverter returns the mock we injected.
        assertSame("getConverter should return the injected mock Converter", mockConverter, resolver.getConverter());
    }
}
