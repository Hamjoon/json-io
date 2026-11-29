package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link JsonReader#getResolver()} method.
 */
public class JsonReader_getResolver_4_SBTest {

    @Test
    public void testGetResolver() throws Exception {
        // Create a JsonReader instance – the concrete input does not matter for this test.
        // The current JsonReader API expects a ReadOptions instance rather than a raw JSON string.
        JsonReader reader = new JsonReader(new ReadOptions());

        // Create a mock Resolver.
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Inject the mock Resolver into the private 'resolver' field of JsonReader.
        java.lang.reflect.Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, mockResolver);

        // Verify that getResolver() returns the injected mock.
        assertSame("JsonReader#getResolver() should return the resolver that was set",
                mockResolver, reader.getResolver());
    }
}
