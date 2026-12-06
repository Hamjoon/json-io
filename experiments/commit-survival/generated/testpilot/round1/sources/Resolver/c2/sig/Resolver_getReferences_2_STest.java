package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_STest {

    @Test
    public void testGetReferences() {
        // Arrange: create a fresh Resolver instance.
        Resolver resolver = new Resolver();

        // Act: obtain the ReferenceTracker from the resolver.
        Object referenceTracker = resolver.getReferences();

        // Assert: the ReferenceTracker should never be null.
        assertNotNull("Resolver#getReferences() must return a non‑null ReferenceTracker", referenceTracker);
    }
}
