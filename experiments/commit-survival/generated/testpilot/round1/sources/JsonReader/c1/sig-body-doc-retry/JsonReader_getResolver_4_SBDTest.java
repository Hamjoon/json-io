package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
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
        ReadOptions defaultOptions = new ReadOptionsBuilder()
                .source("{}")               // the JSON to be read (not actually parsed in this test)
                .build();
        JsonReader defaultReader = new JsonReader(defaultOptions);
        Resolver defaultResolver = defaultReader.getResolver();

        assertNotNull("Default resolver should not be null", defaultResolver);
        // The concrete class name contains "ObjectResolver" in the reference implementation
        assertTrue("Default resolver should be an ObjectResolver",
                defaultResolver.getClass().getSimpleName().contains("ObjectResolver"));

        // 2. Install a mock resolver via ReadOptions and verify that getResolver returns the same instance
        Resolver mockResolver = Mockito.mock(Resolver.class);
        ReadOptions mockOptions = new ReadOptionsBuilder()
                .source("{}")
                .resolver(mockResolver)      // inject the mock resolver
                .build();

        JsonReader readerWithMock = new JsonReader(mockOptions);
        Resolver retrievedResolver = readerWithMock.getResolver();

        assertSame("getResolver should return the resolver that was set via ReadOptions",
                mockResolver, retrievedResolver);
    }
}
