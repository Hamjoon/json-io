package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_4_STest {

    @Test
    public void testGetResolver() {
        // Arrange: create a JsonReader with default ReadOptions and a mock Resolver
        ReadOptions options = new ReadOptions();
        JsonReader reader = new JsonReader(options);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act: set the resolver and retrieve it
        reader.setResolver(mockResolver);
        Resolver actualResolver = reader.getResolver();

        // Assert: the resolver returned by getResolver() is the same instance that was set
        assertSame(
                "JsonReader#getResolver() should return the resolver that was set via setResolver()",
                mockResolver,
                actualResolver
        );
    }
}
