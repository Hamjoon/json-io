package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getConverter_3_STest {

    @Test
    public void testGetConverter() {
        // Act: obtain the Converter from the Resolver via its static accessor
        Converter converter = Resolver.getConverter();

        // Assert: the Converter should never be null
        assertNotNull("Resolver#getConverter() must return a non‑null Converter", converter);
    }
}
