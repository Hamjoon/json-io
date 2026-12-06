package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_STest {

    @Test
    public void testGetResolver() throws Exception {
        // Mock a Resolver instance.
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Construct the JsonReader with the mock resolver.
        // The current JsonReader API provides a constructor that accepts a Resolver.
        JsonReader reader = new JsonReader(mockResolver);

        // Verify that getResolver returns the exact instance that was supplied.
        Resolver returned = reader.getResolver();
        assertSame(
                "The resolver returned by getResolver() should be the one that was set",
                mockResolver, returned);

        // A second call should return the same instance (idempotent behavior).
        assertSame(
                "Subsequent calls to getResolver() must return the same instance",
                mockResolver, reader.getResolver());
    }
}
