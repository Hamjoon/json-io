package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonReader#getResolver()} method.
 */
public class JsonReader_getResolver_4_SBDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a mock Resolver and a JsonReader that uses it.
        Resolver mockResolver = Mockito.mock(Resolver.class);
        ByteArrayInputStream input = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(input, mockResolver);

        // Act: retrieve the resolver from the reader.
        Resolver returnedResolver = reader.getResolver();

        // Assert: the resolver is not null and is the exact instance supplied to the constructor.
        assertNotNull("The resolver returned by JsonReader should not be null", returnedResolver);
        assertSame("JsonReader#getResolver() should return the same Resolver instance that was supplied",
                mockResolver, returnedResolver);
    }
}
