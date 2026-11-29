package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_SBTest {

    @Test
    public void testGetReferences() throws Exception {
        // Arrange: create a JsonReader with a minimal JSON document using the current API
        ReadOptions readOptions = new ReadOptions("{}");
        JsonReader reader = new JsonReader(readOptions);

        // Obtain the Resolver that the JsonReader created internally
        Resolver resolver = reader.getResolver();

        // Act: obtain the internal 'references' field via reflection
        Field referencesField = Resolver.class.getDeclaredField("references");
        referencesField.setAccessible(true);
        ReferenceTracker internalReferences = (ReferenceTracker) referencesField.get(resolver);

        // Assert: the getter returns the exact same instance
        assertNotNull("Internal references field should not be null", internalReferences);
        assertSame("getReferences() should return the internal ReferenceTracker instance",
                internalReferences, resolver.getReferences());
    }
}
