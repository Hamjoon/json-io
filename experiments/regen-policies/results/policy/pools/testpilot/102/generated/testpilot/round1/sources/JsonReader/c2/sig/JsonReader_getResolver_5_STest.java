package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayInputStream;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_STest {

    @Test
    public void testGetResolver() throws Exception {
        // ----- Scenario 1: Resolver supplied via constructor -----
        Resolver mockResolver = Mockito.mock(Resolver.class);
        JsonReader readerWithResolver = new JsonReader(
                new ByteArrayInputStream("{}".getBytes("UTF-8")),
                mockResolver);

        // The resolver returned should be the exact instance we passed in.
        assertSame("Resolver supplied via constructor should be returned",
                mockResolver, readerWithResolver.getResolver());

        // ----- Scenario 2: Default resolver when none is supplied -----
        JsonReader defaultReader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes("UTF-8")));

        // The default resolver should never be null (library guarantees a fallback resolver).
        assertNotNull("Default resolver should not be null", defaultReader.getResolver());

        // The default resolver should be a distinct instance from the mock resolver.
        assertNotSame("Default resolver should be different from the mock resolver",
                mockResolver, defaultReader.getResolver());
    }
}
