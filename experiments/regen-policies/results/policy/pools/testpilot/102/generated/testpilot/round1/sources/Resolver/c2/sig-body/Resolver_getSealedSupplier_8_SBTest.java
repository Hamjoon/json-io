package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link Resolver#getSealedSupplier()}.
 */
public class Resolver_getSealedSupplier_8_SBTest {

    @Test
    public void testGetSealedSupplier() throws Exception {
        // Create a Resolver instance using the default constructor.
        Resolver resolver = new Resolver();

        // Initially the sealedSupplier should be null.
        assertNull("sealedSupplier should be null before any assignment", resolver.getSealedSupplier());

        // Create a mock of the nested SealedSupplier type.
        Resolver.SealedSupplier mockSupplier = Mockito.mock(Resolver.SealedSupplier.class);

        // Use reflection to inject the mock into the private field 'sealedSupplier'.
        Field field = Resolver.class.getDeclaredField("sealedSupplier");
        field.setAccessible(true);
        field.set(resolver, mockSupplier);

        // Verify that getSealedSupplier now returns the mock we injected.
        assertSame("getSealedSupplier should return the injected mock", mockSupplier, resolver.getSealedSupplier());
    }
}
