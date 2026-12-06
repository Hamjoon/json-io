package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver}
     * required for instantiation in the test.
     */
    private static class DummyResolver extends Resolver {
        @Override
        public Class<?> resolveClass(String className) throws ClassNotFoundException {
            // Not needed for this test
            return null;
        }

        @Override
        public Object resolveObject(Object obj) {
            // Not needed for this test
            return obj;
        }
    }

    @Test
    public void testGetConverter() throws Exception {
        // Use a plain Object as a stand‑in for the (non‑public) Converter implementation.
        Object mockConverter = new Object();

        // Instantiate a concrete Resolver.
        Resolver resolver = new DummyResolver();

        // Inject the mock converter via reflection.
        Field converterField = Resolver.class.getDeclaredField("converter");
        converterField.setAccessible(true);
        converterField.set(resolver, mockConverter);

        // Verify that getConverter() returns the exact instance we injected.
        assertSame("Resolver should return the converter that was set", mockConverter, resolver.getConverter());

        // Verify behaviour when the internal converter is null.
        converterField.set(resolver, null);
        assertNull("Resolver should return null when no converter is set", resolver.getConverter());
    }
}
