package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_STest {

    @Test
    public void testGetResolver() throws Exception {
        // ----- Scenario 1: Resolver supplied via ReadOptions -----
        Resolver mockResolver = Mockito.mock(Resolver.class);
        ReadOptions optionsWithResolver = new ReadOptions(
                new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)),
                mockResolver);
        JsonReader readerWithResolver = new JsonReader(optionsWithResolver);

        // The resolver returned should be the exact instance we passed in.
        assertSame("Resolver supplied via ReadOptions should be returned",
                mockResolver, readerWithResolver.getResolver());

        // ----- Scenario 2: Default resolver when none is supplied -----
        ReadOptions defaultOptions = new ReadOptions(
                new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)));
        JsonReader defaultReader = new JsonReader(defaultOptions);

        // The default resolver should never be null (library guarantees a fallback resolver).
        assertNotNull("Default resolver should not be null", defaultReader.getResolver());

        // The default resolver should be a distinct instance from the mock resolver.
        assertNotSame("Default resolver should be different from the mock resolver",
                mockResolver, defaultReader.getResolver());
    }
}
