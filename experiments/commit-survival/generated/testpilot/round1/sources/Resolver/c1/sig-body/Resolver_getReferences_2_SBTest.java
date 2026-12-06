package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Resolver_getReferences_2_SBTest {

    @Test
    public void testGetReferences() throws Exception {
        // Arrange: create a Resolver with minimal, valid constructor arguments
        JsonReader reader = new JsonReader("{}");
        JsonObject jsonObject = new JsonObject();
        Object root = new Object();
        Resolver resolver = new Resolver(reader, jsonObject, Object.class, root, true);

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
