package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getReadOptions()}.
 */
public class Resolver_getReadOptions_1_SBTest {

    @Test
    public void testGetReadOptions() {
        // Arrange: create a mock Options instance (the type used by JsonReader)
        JsonReader.Options mockOptions = Mockito.mock(JsonReader.Options.class);

        // Act: construct a concrete Resolver with the mocked Options.
        // Resolver is abstract, so we provide minimal implementations for the abstract methods.
        Resolver resolver = new Resolver(mockOptions) {
            @Override
            public Object resolveObject(Object obj, String path) {
                // simple pass‑through implementation for the test
                return obj;
            }

            @Override
            public Class<?> resolveClass(String className) {
                // not needed for this test
                return null;
            }
        };

        // Assert: the Options returned by the resolver is the same instance supplied to it.
        assertSame(
                "Resolver should return the Options supplied by JsonReader",
                mockOptions,
                resolver.getReadOptions()
        );
    }
}
