package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SBTest {

    @Test
    public void testGetResolver() {
        // Arrange: a simple JSON payload and a mock Resolver
        String json = "{}";
        JsonReader.Resolver mockResolver = Mockito.mock(JsonReader.Resolver.class);

        // Act: create a JsonReader with the mock resolver
        JsonReader reader = new JsonReader(json, mockResolver);

        // Assert: the resolver returned by getResolver() is the same instance we supplied
        assertSame("JsonReader should return the resolver supplied via constructor",
                mockResolver, reader.getResolver());
    }
}
