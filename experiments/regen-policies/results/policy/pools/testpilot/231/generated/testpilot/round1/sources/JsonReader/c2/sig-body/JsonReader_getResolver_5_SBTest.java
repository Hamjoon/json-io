package com.cedarsoftware.io;

import com.cedarsoftware.util.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SBTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a mock Resolver and a JsonReader that uses it
        Resolver mockResolver = Mockito.mock(Resolver.class);
        ByteArrayInputStream input = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));

        // JsonReader has a constructor that accepts an InputStream and a Resolver
        JsonReader reader = new JsonReader(input, mockResolver);

        // Act: retrieve the resolver from the reader
        Resolver actualResolver = reader.getResolver();

        // Assert: the resolver returned is the same instance that was supplied
        assertSame("JsonReader should return the resolver supplied at construction", mockResolver, actualResolver);
    }
}
