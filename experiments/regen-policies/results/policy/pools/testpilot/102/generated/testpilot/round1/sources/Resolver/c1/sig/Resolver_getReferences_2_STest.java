package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // Arrange: create a fresh Resolver instance
        Resolver resolver = new Resolver();

        // Act: obtain the ReferenceTracker twice
        Object firstCall = resolver.getReferences();
        Object secondCall = resolver.getReferences();

        // Assert: the returned object is never null
        assertNotNull("Resolver#getReferences() should never return null", firstCall);
        // Assert: subsequent calls return the same instance (cached)
        assertSame("Resolver#getReferences() should return the same instance on repeated calls",
                firstCall, secondCall);
    }
}
