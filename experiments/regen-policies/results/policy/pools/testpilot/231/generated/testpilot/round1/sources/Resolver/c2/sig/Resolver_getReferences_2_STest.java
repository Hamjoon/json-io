package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // Arrange: create a fresh Resolver instance.
        Resolver resolver = new Resolver();

        // Act: obtain the ReferenceTracker twice.
        Object firstCall = resolver.getReferences();
        Object secondCall = resolver.getReferences();

        // Assert: the returned object is never null and the same instance is returned on each call.
        assertNotNull("Resolver#getReferences() must never return null", firstCall);
        assertSame("Resolver#getReferences() should return the same instance on repeated calls",
                firstCall, secondCall);
    }
}
