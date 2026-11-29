package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SBDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a simple JSON payload and a mock Resolver.
        String json = "{}";
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act: construct a JsonReader with the mock Resolver.
        ByteArrayInputStream input = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        JsonReader reader = new JsonReader(input, mockResolver);

        // Assert: the resolver returned by getResolver() is the same instance that was supplied.
        assertSame(
                "JsonReader should return the Resolver that was provided at construction",
                mockResolver,
                reader.getResolver()
        );
    }
}
