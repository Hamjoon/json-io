package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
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
        // Arrange: create a mock Resolver and a JsonReader that uses it via ReadOptions
        Resolver mockResolver = Mockito.mock(Resolver.class);
        ByteArrayInputStream input = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));

        // Build ReadOptions with the mock resolver
        ReadOptions options = ReadOptions.builder()
                                         .resolver(mockResolver)
                                         .build();

        // JsonReader constructor that accepts an InputStream and ReadOptions
        JsonReader reader = new JsonReader(input, options);

        // Act: retrieve the resolver from the reader
        Resolver actualResolver = reader.getResolver();

        // Assert: the resolver returned is the same instance that was supplied
        assertSame("JsonReader should return the resolver supplied at construction",
                   mockResolver, actualResolver);
    }
}
