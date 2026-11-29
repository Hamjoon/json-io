package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_STest {

    @Test
    public void testGetResolver() throws Exception {
        // Arrange: create a JsonReader for a minimal JSON document
        JsonReader reader = new JsonReader("{}");

        // Create a mock Resolver
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act: set the mock resolver on the reader and retrieve it
        reader.setResolver(mockResolver);
        Resolver returnedResolver = reader.getResolver();

        // Assert: the resolver returned by getResolver() is the same instance we set
        assertSame("JsonReader should return the resolver that was set via setResolver()", 
                   mockResolver, returnedResolver);
    }
}
