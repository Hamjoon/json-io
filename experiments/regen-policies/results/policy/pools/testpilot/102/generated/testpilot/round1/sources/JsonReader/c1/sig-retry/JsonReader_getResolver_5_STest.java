package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_STest {

    @Test
    public void testGetResolver() throws Exception {
        // Arrange: create a mock Resolver
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Create ReadOptions with the mock resolver
        ReadOptions options = new ReadOptions();
        options.setResolver(mockResolver);

        // Act: create JsonReader with the options and retrieve the resolver
        JsonReader reader = new JsonReader(options);
        Resolver returnedResolver = reader.getResolver();

        // Assert: the resolver returned by getResolver() is the same instance we set
        assertSame(
                "JsonReader should return the resolver that was set via ReadOptions",
                mockResolver,
                returnedResolver
        );
    }
}
