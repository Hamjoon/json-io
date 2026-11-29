package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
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

        // Act: create a JsonReader with the appropriate ReadOptions and obtain its resolver.
        ReadOptions options = new ReadOptions();
        options.setJson(json);                 // supply the JSON to the options
        JsonReader reader = new JsonReader(options);
        Resolver resolver = reader.getResolver();

        // Assert: the resolver should never be null and, with default settings, be an ObjectResolver.
        assertNotNull("Resolver should not be null", resolver);
        assertThat("Resolver should be an instance of ObjectResolver by default",
                resolver, instanceOf(ObjectResolver.class));
    }
}
