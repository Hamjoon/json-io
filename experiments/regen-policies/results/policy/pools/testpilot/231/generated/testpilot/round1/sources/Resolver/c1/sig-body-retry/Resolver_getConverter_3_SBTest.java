package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver}
     * so that we can instantiate it in the test.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Class resolveClass(String className) throws ClassNotFoundException {
            // Simple implementation sufficient for the test – just delegate to Class.forName.
            return Class.forName(className);
        }

        @Override
        public Object resolveObject(Object obj) {
            // No special resolution needed for this test.
            return obj;
        }
    }

    @Test
    public void testGetConverter() throws Exception {
        // Arrange: create a mock Converter and inject it into a fresh Resolver instance.
        Converter mockConverter = Mockito.mock(Converter.class);
        Resolver resolver = new TestResolver();

        // Use reflection to set the private 'converter' field.
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Act: retrieve the converter via the public getter.
        Converter actualConverter = resolver.getConverter();

        // Assert: the returned instance is exactly the one we injected.
        assertSame("Resolver#getConverter() should return the injected Converter instance",
                mockConverter, actualConverter);
    }
}
