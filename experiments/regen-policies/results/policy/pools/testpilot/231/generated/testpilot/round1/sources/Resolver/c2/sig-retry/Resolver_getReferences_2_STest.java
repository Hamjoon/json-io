package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // Arrange: create a concrete Resolver instance via an anonymous subclass.
        Resolver resolver = new Resolver() {
            // No abstract methods need to be overridden for the purpose of this test.
            // If Resolver declares abstract methods, they can be given empty implementations here.
        };

        // Act: obtain the ReferenceTracker twice.
        Object firstCall = resolver.getReferences();
        Object secondCall = resolver.getReferences();

        // Assert: the returned object is never null and the same instance is returned on each call.
        assertNotNull("Resolver#getReferences() must never return null", firstCall);
        assertSame("Resolver#getReferences() should return the same instance on repeated calls",
                firstCall, secondCall);
    }
}
