package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.Resolver.SealedSupplier;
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
        // Create a Resolver instance using the default constructor.
        Resolver resolver = new Resolver();

        // Initially the sealedSupplier field should be null.
        assertNull("sealedSupplier should be null before any assignment", resolver.getSealedSupplier());

        // Create a mock SealedSupplier.
        SealedSupplier mockSupplier = Mockito.mock(SealedSupplier.class);

        // Use reflection to inject the mock into the private field.
        Field sealedField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedField.setAccessible(true);
        sealedField.set(resolver, mockSupplier);

        // Now getSealedSupplier should return the mock we injected.
        SealedSupplier returned = resolver.getSealedSupplier();
        assertSame("getSealedSupplier should return the injected mock instance", mockSupplier, returned);
    }
}
