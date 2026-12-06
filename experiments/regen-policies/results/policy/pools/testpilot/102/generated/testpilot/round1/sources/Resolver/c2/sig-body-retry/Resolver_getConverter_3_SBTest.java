package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link Resolver#getConverter()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The {@code Converter} type does not exist in the library – a simple placeholder is provided.</li>
 *   <li>{@code Resolver} is abstract and cannot be instantiated directly – a minimal concrete subclass is created.</li>
 * </ul>
 */
public class Resolver_getConverter_3_SBTest {

    /** Simple placeholder for the missing {@code Converter} type. */
    public static class Converter {
        // No behaviour needed – it is only used as a mock.
    }

    /** Minimal concrete implementation of the abstract {@code Resolver}. */
    private static class TestResolver extends Resolver {
        @Override
        public Class<?> getClassFromId(String id) {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        public String getIdFromClass(Class<?> clazz) {
            // Not needed for this test – return null.
            return null;
        }

        // If future versions of {@code Resolver} add more abstract methods,
        // they can be safely stubbed here with trivial implementations.
    }

    @Test
    public void testGetConverter() {
        // Use the concrete subclass so we can instantiate a Resolver.
        Resolver resolver = new TestResolver();

        // By default the internal converter field should be null.
        assertNull("Converter should be null before it is set", resolver.getConverter());

        // Create a mock of the placeholder Converter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Inject the mock into the private 'converter' field via reflection.
        try {
            Field converterField = Resolver.class.getDeclaredField("converter");
            converterField.setAccessible(true);
            converterField.set(resolver, mockConverter);
        } catch (Exception e) {
            fail("Failed to set mock converter via reflection: " + e);
        }

        // Verify that getConverter returns the injected mock.
        assertSame("getConverter should return the injected mock Converter",
                mockConverter, resolver.getConverter());
    }
}
