package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // Create a mock of the abstract Resolver that delegates to real methods.
        // This avoids having to provide concrete implementations for the abstract members.
        Resolver resolver = mock(Resolver.class, CALLS_REAL_METHODS);

        // Act: obtain the ReferenceTracker twice
        Object firstCall = resolver.getReferences();
        Object secondCall = resolver.getReferences();

        // Assert: the returned object is never null
        assertNotNull("Resolver#getReferences() should never return null", firstCall);
        // Assert: subsequent calls return the same instance (cached)
        assertSame(
                "Resolver#getReferences() should return the same instance on repeated calls",
                firstCall,
                secondCall
        );
    }
}
