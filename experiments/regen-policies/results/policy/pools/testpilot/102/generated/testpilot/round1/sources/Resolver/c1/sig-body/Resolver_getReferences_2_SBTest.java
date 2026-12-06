package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_SBTest {

    @Test
    public void testGetReferences() {
        // Create a new Resolver instance.
        Resolver resolver = new Resolver();

        // The ReferenceTracker returned by getReferences() must never be null.
        assertNotNull("Resolver.getReferences() should return a non‑null ReferenceTracker", resolver.getReferences());

        // Subsequent calls must return the same instance (the internal field is returned, not a copy).
        assertSame("Resolver.getReferences() should return the same ReferenceTracker instance on repeated calls",
                resolver.getReferences(),
                resolver.getReferences());
    }
}
