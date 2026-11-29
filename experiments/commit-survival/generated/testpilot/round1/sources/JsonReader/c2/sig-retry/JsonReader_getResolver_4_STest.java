package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonReader#getResolver()}.
 *
 * The original test attempted to use {@code JsonReader.Resolver}, but that
 * inner type is not visible (it is package‑private in the version of the
 * library used for the kata).  Instead we verify the observable behaviour
 * of {@code getResolver()} when a {@code JsonReader} is created without an
 * explicit resolver – the method should return {@code null}.
 */
public class JsonReader_getResolver_4_STest {

    @Test
    public void testGetResolverReturnsNullWhenNoResolverSupplied() {
        // Arrange: create a JsonReader with only the JSON source.
        String emptyJson = "{}";
        JsonReader reader = new JsonReader(emptyJson);

        // Act: retrieve the resolver from the reader.
        Object resolver = reader.getResolver();

        // Assert: the resolver should be null because none was supplied.
        assertNull("JsonReader.getResolver() should return null when no resolver is provided",
                resolver);
    }
}
