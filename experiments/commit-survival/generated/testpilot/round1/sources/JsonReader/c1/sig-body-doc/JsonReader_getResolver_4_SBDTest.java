package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_4_SBDTest {

    @Test
    public void testGetResolver() {
        // 1. Verify the default resolver is non‑null and is an ObjectResolver (or a subclass thereof)
        JsonReader defaultReader = new JsonReader("{}");
        Resolver defaultResolver = defaultReader.getResolver();
        assertNotNull("Default resolver should not be null", defaultResolver);
        // The concrete class name contains "ObjectResolver" in the reference implementation
        assertTrue("Default resolver should be an ObjectResolver",
                defaultResolver.getClass().getSimpleName().contains("ObjectResolver"));

        // 2. Install a mock resolver and verify that getResolver returns the same instance
        Resolver mockResolver = Mockito.mock(Resolver.class);
        JsonReader readerWithMock = new JsonReader("{}");
        readerWithMock.setResolver(mockResolver);
        Resolver retrievedResolver = readerWithMock.getResolver();

        assertSame("getResolver should return the resolver that was set via setResolver",
                mockResolver, retrievedResolver);
    }
}
