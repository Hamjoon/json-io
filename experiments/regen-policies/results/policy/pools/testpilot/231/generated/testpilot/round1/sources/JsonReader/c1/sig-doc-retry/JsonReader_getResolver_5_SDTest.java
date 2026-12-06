package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a JsonReader with the default read options.
        ReadOptions options = new ReadOptions();          // default options
        JsonReader reader = new JsonReader(options);     // construct the reader

        // Act: obtain the resolver used by the reader.
        Resolver resolver = reader.getResolver();

        // Assert: the resolver must be non‑null and be the default ObjectResolver implementation.
        assertNotNull("Resolver should not be null", resolver);
        // The concrete class is a private static inner class named ObjectResolver inside JsonReader.
        // Since it is not visible, we verify its name instead of using instanceof.
        assertThat("Resolver should be the default ObjectResolver implementation",
                resolver.getClass().getSimpleName(), is("ObjectResolver"));
    }
}
