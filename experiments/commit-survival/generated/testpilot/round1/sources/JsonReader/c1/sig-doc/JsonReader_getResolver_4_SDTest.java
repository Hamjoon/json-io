package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_4_SDTest {

    @Test
    public void testGetResolver() {
        // Arrange: a minimal JSON document – the content is irrelevant for the resolver itself.
        String json = "{\"key\":\"value\"}";

        // Act: create a JsonReader and obtain its resolver.
        JsonReader reader = new JsonReader(json);
        Resolver resolver = reader.getResolver();

        // Assert: the resolver should never be null and, with default settings, be an ObjectResolver.
        assertNotNull("Resolver should not be null", resolver);
        assertThat("Resolver should be an instance of ObjectResolver by default",
                resolver, instanceOf(ObjectResolver.class));
    }
}
