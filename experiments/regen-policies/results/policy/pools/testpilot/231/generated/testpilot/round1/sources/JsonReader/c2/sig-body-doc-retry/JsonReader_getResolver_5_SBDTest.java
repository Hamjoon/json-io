package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SBDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a JsonReader with the default ObjectResolver.
        // The JsonReader class does not provide a no‑arg constructor; the constructor that
        // accepts a Resolver gives us a reader that will use the supplied resolver.
        JsonReader reader = new JsonReader(new ObjectResolver());

        // Act: obtain the resolver used by the reader.
        Resolver resolver = reader.getResolver();

        // Assert: the resolver should never be null and should be the default ObjectResolver.
        assertNotNull("Resolver should not be null", resolver);
        assertThat("Resolver should be an instance of ObjectResolver",
                resolver, Matchers.instanceOf(ObjectResolver.class));
    }
}
