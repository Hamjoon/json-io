package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_STest {

    @Test
    public void testGetResolver() throws Exception {
        // Create a JsonReader with a minimal JSON payload.
        JsonReader reader = new JsonReader("{}");

        // By default no resolver should be configured.
        assertNull("Resolver should be null before it is set", reader.getResolver());

        // Create a mock Resolver and install it.
        JsonReader.Resolver mockResolver = Mockito.mock(JsonReader.Resolver.class);
        // JsonReader provides a setter for the resolver (standard in json‑io).
        reader.setResolver(mockResolver);

        // The getter must return the exact instance that was set.
        assertSame("Getter must return the resolver that was set", mockResolver, reader.getResolver());
    }
}
