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
        // Arrange: create a JsonReader and a mock Resolver
        JsonReader reader = new JsonReader("{}");
        JsonReader.Resolver mockResolver = Mockito.mock(JsonReader.Resolver.class);

        // Act: set the resolver and retrieve it
        reader.setResolver(mockResolver);
        JsonReader.Resolver actualResolver = reader.getResolver();

        // Assert: the resolver returned by getResolver() is the same instance that was set
        assertSame("JsonReader#getResolver() should return the resolver that was set via setResolver()", 
                   mockResolver, actualResolver);
    }
}
