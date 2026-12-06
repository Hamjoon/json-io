package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Resolver.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class Resolver_getConverter_3_SBTest {

    @Test
    public void testGetConverter() throws Exception {
        // Create a Resolver instance
        Resolver resolver = new Resolver();

        // Create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Inject the mock into the private 'converter' field via reflection
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Verify that getConverter returns the injected mock
        assertSame("Resolver#getConverter should return the injected converter",
                mockConverter, resolver.getConverter());

        // Also verify that a freshly‑constructed Resolver provides a non‑null default converter
        Resolver defaultResolver = new Resolver();
        assertNotNull("Resolver#getConverter should never return null for a default instance",
                defaultResolver.getConverter());
    }
}
