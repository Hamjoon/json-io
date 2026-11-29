package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_getSealedSupplier_8_SBTest {

    // A simple sealed hierarchy for testing (Java 17+)
    public sealed class MySealed permits MySub { }
    public final class MySub extends MySealed { }

    @Test
    public void testGetSealedSupplier() {
        // Arrange – create a Resolver instance (uses the default constructor)
        Resolver resolver = new Resolver();

        // Act – obtain the SealedSupplier from the resolver
        Resolver.SealedSupplier sealedSupplier = resolver.getSealedSupplier();

        // Assert – the supplier must be non‑null
        assertNotNull("Resolver should provide a non‑null SealedSupplier", sealedSupplier);

        // The supplier should correctly identify a sealed class
        assertTrue("SealedSupplier must recognise a sealed class",
                sealedSupplier.isSealed(MySealed.class));

        // And it must correctly recognise a non‑sealed class
        assertFalse("SealedSupplier must recognise a non‑sealed class",
                sealedSupplier.isSealed(String.class));
    }
}
