package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_getReferences_2_SBTest {

    @Test
    public void testGetReferences() {
        // Create a new Resolver instance
        Resolver resolver = new Resolver();

        // The references object should never be null
        ReferenceTracker first = resolver.getReferences();
        assertNotNull("Resolver#getReferences() should return a non‑null ReferenceTracker", first);

        // Subsequent calls should return the same instance (cached)
        ReferenceTracker second = resolver.getReferences();
        assertSame("Resolver#getReferences() should return the same ReferenceTracker instance on repeated calls", first, second);
    }
}
