package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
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
        // Create a JsonReader with a minimal JSON payload.
        JsonReader reader = new JsonReader("{}");

        // Mock a Resolver instance.
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Install the mock resolver into the reader.
        reader.setResolver(mockResolver);

        // Verify that getResolver returns the exact instance that was set.
        Resolver returned = reader.getResolver();
        assertSame("The resolver returned by getResolver() should be the one that was set",
                mockResolver, returned);

        // A second call should return the same instance (idempotent behavior).
        assertSame("Subsequent calls to getResolver() must return the same instance",
                mockResolver, reader.getResolver());
    }
}
