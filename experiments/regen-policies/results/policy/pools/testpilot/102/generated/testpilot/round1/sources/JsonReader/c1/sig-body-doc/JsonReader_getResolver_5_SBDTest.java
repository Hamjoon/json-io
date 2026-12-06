package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SBDTest {

    @Test
    public void testGetResolver() throws Exception {
        // Create a JsonReader with a minimal JSON payload.
        JsonReader reader = new JsonReader("{}");

        // 1. Verify that the default resolver is non‑null (the library always creates one).
        Resolver defaultResolver = reader.getResolver();
        assertNotNull("Default resolver should not be null", defaultResolver);

        // 2. Replace the resolver via reflection with a mock and verify that getResolver()
        //    returns the injected instance.
        Resolver mockResolver = org.mockito.Mockito.mock(Resolver.class);
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        Resolver returnedResolver = reader.getResolver();
        assertSame("getResolver should return the resolver that was injected", mockResolver, returnedResolver);
    }
}
