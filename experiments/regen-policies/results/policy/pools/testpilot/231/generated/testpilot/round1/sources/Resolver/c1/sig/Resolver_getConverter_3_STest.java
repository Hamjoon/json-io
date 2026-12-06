package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getConverter_3_STest {

    @Test
    public void testGetConverter() {
        // Arrange: create a fresh Resolver instance
        Resolver resolver = new Resolver();

        // Act: obtain the Converter from the Resolver
        Resolver.Converter converter = resolver.getConverter();

        // Assert: the Converter should never be null
        assertNotNull("Resolver#getConverter() must return a non‑null Converter", converter);
    }
}
