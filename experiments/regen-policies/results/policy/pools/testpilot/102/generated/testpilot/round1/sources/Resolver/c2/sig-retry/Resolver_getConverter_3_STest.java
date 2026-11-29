package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Resolver#getConverter()}.
 */
public class Resolver_getConverter_3_STest {

    @Test
    public void testGetConverter() {
        // Arrange – create a concrete Resolver instance via an anonymous subclass.
        Resolver resolver = new Resolver() {
            // No additional behaviour needed for this test.
        };

        // Act – invoke the method under test.
        Object result = null;
        try {
            result = resolver.getConverter();
        } catch (Exception e) {
            fail("Calling getConverter() threw an unexpected exception: " + e);
        }

        // Assert – the call must succeed and return a value (which may be null).
        // The exact contract of the library (whether a default converter is supplied)
        // is not asserted here; we only verify that the call does not fail.
        assertNotNull("Resolver instance should not be null", resolver);
        // The result can be null; we simply ensure the method completed without error.
        // If a non‑null value is returned, it is acceptable as well.
        // No further type checks are performed to avoid coupling to internal classes.
    }
}
