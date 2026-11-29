package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 */
public class Resolver_getSealedSupplier_7_STest {

    @Test
    public void testGetSealedSupplier() {
        // Arrange: create a Resolver instance
        Resolver resolver = new Resolver();

        // Act: obtain the sealed supplier
        Supplier<JsonObject> sealedSupplier = resolver.getSealedSupplier();

        // Assert: the supplier should not be null
        assertNotNull("The sealed supplier must not be null", sealedSupplier);

        // Act: invoke the supplier twice
        JsonObject first = sealedSupplier.get();
        JsonObject second = sealedSupplier.get();

        // Assert: each invocation should return a non‑null JsonObject
        assertNotNull("First JsonObject from supplier must not be null", first);
        assertNotNull("Second JsonObject from supplier must not be null", second);

        // Assert: the two JsonObject instances must be distinct (supplier creates a new instance each time)
        assertNotSame("Supplier should produce a new JsonObject on each call", first, second);

        // Assert: the JsonObject should initially be empty (no fields added yet)
        assertTrue("Newly created JsonObject should have no entries", first.isEmpty());
        assertTrue("Newly created JsonObject should have no entries", second.isEmpty());
    }
}
