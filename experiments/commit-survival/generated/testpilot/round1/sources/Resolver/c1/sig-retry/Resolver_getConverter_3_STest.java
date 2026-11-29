package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_STest {

    @Test
    public void testGetConverter() {
        // Arrange: create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: construct a concrete Resolver with the mock Converter
        Resolver resolver = new Resolver(mockConverter) {
            @Override
            public Class<?> resolveClass(String className) {
                // For the purpose of this test we don't need any real resolution logic.
                return null;
            }

            @Override
            public Object resolveObject(Object obj) {
                // Return the object unchanged.
                return obj;
            }
        };

        // Assert: the resolver returns the same Converter instance
        assertSame(
                "Resolver.getConverter() should return the Converter that was supplied via constructor",
                mockConverter,
                resolver.getConverter()
        );
    }
}
