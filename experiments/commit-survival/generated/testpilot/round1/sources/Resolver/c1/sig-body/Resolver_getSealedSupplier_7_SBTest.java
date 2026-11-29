package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class Resolver_getSealedSupplier_7_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Verify the default state – the sealed supplier should be null
        Resolver defaultResolver = new Resolver();
        assertNull("Default sealedSupplier should be null", defaultResolver.getSealedSupplier());

        // Create a mock SealedSupplier
        Resolver.SealedSupplier mockSupplier = Mockito.mock(Resolver.SealedSupplier.class);

        // Inject the mock into the Resolver instance via reflection
        Resolver resolver = new Resolver();
        Field sealedSupplierField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedSupplierField.setAccessible(true);
        sealedSupplierField.set(resolver, mockSupplier);

        // Verify that getSealedSupplier returns the injected mock
        assertSame("getSealedSupplier should return the injected mock", mockSupplier, resolver.getSealedSupplier());
    }
}
