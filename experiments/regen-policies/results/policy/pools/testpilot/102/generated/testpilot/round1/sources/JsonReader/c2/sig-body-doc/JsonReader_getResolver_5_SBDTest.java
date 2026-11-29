package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SBDTest {

    @Test
    public void testGetResolver() throws Exception {
        // Create a JsonReader instance with a minimal JSON payload.
        JsonReader reader = new JsonReader("{}");

        // Verify that the default resolver is non‑null (sanity check).
        assertNotNull("Default resolver should not be null", reader.getResolver());

        // Create a mock Resolver and inject it via reflection.
        JsonReader.Resolver mockResolver = Mockito.mock(JsonReader.Resolver.class);
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        // The getter should now return the mock we injected.
        JsonReader.Resolver returnedResolver = reader.getResolver();
        assertSame("getResolver() should return the resolver that was set", mockResolver, returnedResolver);
    }
}
