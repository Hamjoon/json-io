package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonReader#getResolver()}.
 */
public class JsonReader_getResolver_5_SDTest {

    @Test
    public void testGetResolver() {
        // Arrange: create a JsonReader for a minimal JSON document using the public ReadOptions constructor.
        ReadOptions options = new ReadOptions("{}");
        JsonReader reader = new JsonReader(options);

        // Act: obtain the resolver used by the reader.
        Resolver resolver = reader.getResolver();

        // Assert: the resolver must be non‑null.
        assertNotNull("Resolver should not be null", resolver);

        // The concrete class is a private static inner class named ObjectResolver inside JsonReader.
        // Since it is not accessible, verify its type by checking the class name.
        String resolverClassName = resolver.getClass().getSimpleName();
        assertTrue(
                "Resolver should be the default ObjectResolver implementation, but was: " + resolverClassName,
                resolverClassName.equals("ObjectResolver") ||
                resolverClassName.endsWith("ObjectResolver")
        );
    }
}
