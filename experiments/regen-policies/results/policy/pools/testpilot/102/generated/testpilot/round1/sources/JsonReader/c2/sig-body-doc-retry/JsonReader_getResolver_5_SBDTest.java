package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.util.io.ReadOptions;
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
        // Create a JsonReader instance using the public constructor that accepts ReadOptions.
        ReadOptions options = new ReadOptions();               // default options are fine for this test
        JsonReader reader = new JsonReader(options);

        // Verify that the default resolver is non‑null (sanity check).
        assertNotNull("Default resolver should not be null", reader.getResolver());

        // Resolve the (possibly non‑public) Resolver type via reflection.
        Class<?> resolverClass = Class.forName("com.cedarsoftware.io.JsonReader$Resolver");

        // Create a mock Resolver instance.
        Object mockResolver = Mockito.mock((Class) resolverClass);

        // Inject the mock resolver into the JsonReader instance via reflection.
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        // The getter should now return the mock we injected.
        Object returnedResolver = reader.getResolver();
        assertSame("getResolver() should return the resolver that was set", mockResolver, returnedResolver);
    }
}
