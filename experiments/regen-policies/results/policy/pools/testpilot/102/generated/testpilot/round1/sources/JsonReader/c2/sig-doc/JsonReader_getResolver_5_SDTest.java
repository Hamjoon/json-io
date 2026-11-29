package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a JsonReader for a minimal JSON document.
        JsonReader reader = new JsonReader("{}");

        // Act: obtain the resolver used by the reader.
        Resolver resolver = reader.getResolver();

        // Assert: the resolver must be non‑null and be the default ObjectResolver implementation.
        assertNotNull("Resolver should not be null", resolver);
        // The concrete class is a private static inner class named ObjectResolver inside JsonReader.
        // We verify its type via instanceof check against the known outer class.
        assertThat("Resolver should be an instance of JsonReader.ObjectResolver",
                resolver, instanceOf(JsonReader.ObjectResolver.class));
    }
}
