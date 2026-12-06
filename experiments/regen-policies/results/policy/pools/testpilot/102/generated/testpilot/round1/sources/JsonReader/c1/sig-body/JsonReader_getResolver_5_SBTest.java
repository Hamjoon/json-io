package com.cedarsoftware.io;

import com.cedarsoftware.util.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SBTest {

    @Test
    public void testGetResolver() {
        // 1. When no resolver is supplied the method should return null.
        JsonReader defaultReader = new JsonReader("{}");
        assertNull("Resolver should be null when not configured", defaultReader.getResolver());

        // 2. When a resolver is supplied via Options it should be returned unchanged.
        Resolver mockResolver = Mockito.mock(Resolver.class);
        JsonReader.Options options = new JsonReader.Options();
        options.setResolver(mockResolver);

        JsonReader customReader = new JsonReader("{}", options);
        assertSame("Resolver returned should be the same instance that was set in Options",
                mockResolver, customReader.getResolver());
    }
}
