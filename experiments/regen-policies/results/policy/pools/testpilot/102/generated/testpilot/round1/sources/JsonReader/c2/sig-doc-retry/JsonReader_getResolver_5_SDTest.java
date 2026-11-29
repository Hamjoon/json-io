package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a JsonReader with the default ReadOptions.
        ReadOptions options = new ReadOptions();               // default options
        JsonReader reader = new JsonReader(options);

        // Act: obtain the resolver used by the reader.
        Resolver resolver = reader.getResolver();

        // Assert: the resolver must be non‑null and be the default ObjectResolver implementation.
        assertNotNull("Resolver should not be null", resolver);

        // The default resolver is a private static inner class named ObjectResolver inside JsonReader.
        // Because the class is private we cannot reference it directly; instead we verify its
        // enclosing class and its simple name.
        Class<?> resolverClass = resolver.getClass();
        assertEquals("Resolver should be defined inside JsonReader",
                     JsonReader.class, resolverClass.getEnclosingClass());
        assertThat("Resolver class name should be ObjectResolver",
                   resolverClass.getSimpleName(), equalTo("ObjectResolver"));
    }
}
