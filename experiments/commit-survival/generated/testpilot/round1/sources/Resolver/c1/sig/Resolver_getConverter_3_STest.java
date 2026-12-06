package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Converter;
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

        // Act: construct a Resolver with the mock Converter
        Resolver resolver = new Resolver(mockConverter);

        // Assert: the resolver returns the same Converter instance
        assertSame(
                "Resolver.getConverter() should return the Converter that was supplied via constructor",
                mockConverter,
                resolver.getConverter()
        );
    }
}
