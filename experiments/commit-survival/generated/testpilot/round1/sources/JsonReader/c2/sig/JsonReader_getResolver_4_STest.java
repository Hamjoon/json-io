package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_4_STest {

    @Test
    public void testGetResolver() {
        // Arrange: create a mock Resolver and a JsonReader that uses it.
        JsonReader.Resolver mockResolver = Mockito.mock(JsonReader.Resolver.class);
        String emptyJson = "{}";

        // JsonReader has a constructor that accepts the JSON source and a Resolver.
        JsonReader reader = new JsonReader(emptyJson, mockResolver);

        // Act: retrieve the resolver from the reader.
        JsonReader.Resolver actualResolver = reader.getResolver();

        // Assert: the resolver returned is the same instance that was supplied.
        assertSame("JsonReader should return the resolver that was supplied at construction time",
                mockResolver, actualResolver);
    }
}
