package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 */
public class Resolver_getSealedSupplier_7_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Create a Resolver instance using a mock that calls real methods.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Initially the sealedSupplier field should be null.
        assertNull("sealedSupplier should be null before any assignment", resolver.getSealedSupplier());

        // Create a mock SealedSupplier.
        Resolver.SealedSupplier mockSupplier = Mockito.mock(Resolver.SealedSupplier.class);

        // Use reflection to inject the mock into the private field.
        Field sealedField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedField.setAccessible(true);
        sealedField.set(resolver, mockSupplier);

        // Now getSealedSupplier should return the mock we injected.
        Resolver.SealedSupplier returned = resolver.getSealedSupplier();
        assertSame("getSealedSupplier should return the injected mock instance", mockSupplier, returned);
    }
}
