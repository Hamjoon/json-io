package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Verifies that {@link JsonReader#getResolver()} returns the resolver that was supplied to the
 * {@link JsonReader} instance. The {@link JsonReader} class does not have a constructor that
 * accepts a raw JSON {@code String}; instead it provides a constructor that takes a {@link Resolver}
 * (or a {@link ReadOptions}).  Supplying the mock resolver directly via the appropriate constructor
 * eliminates the need for reflection and matches the public API.
 */
public class JsonReader_getResolver_5_SBTest {

    @Test
    public void testGetResolver() {
        // Arrange – create a mock Resolver
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act – instantiate JsonReader with the mock resolver
        JsonReader reader = new JsonReader(mockResolver);

        // Assert – getResolver should return the same instance that was supplied
        assertSame("JsonReader#getResolver() should return the resolver that was set",
                mockResolver, reader.getResolver());
    }
}
