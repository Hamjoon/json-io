package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.util.NavigableSet;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SealableNavigableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() throws Exception {
        // Arrange
        Resolver resolver = mock(Resolver.class);
        // Resolver#getSealedSupplier returns a SealedSupplier (which extends Supplier)
        SealedSupplier sealedSupplier = mock(SealedSupplier.class);
        when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);

        JsonObject jsonObject = new JsonObject(); // placeholder – content not used

        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act
        Object result = factory.newInstance(NavigableSet.class, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableNavigableSet",
                result instanceof SealableNavigableSet);
        @SuppressWarnings("unchecked")
        SealableNavigableSet<Object> set = (SealableNavigableSet<Object>) result;

        // The newly created set should be empty
        assertTrue("Newly created SealableNavigableSet should be empty", set.isEmpty());

        // Verify that the resolver's sealed supplier was retrieved exactly once
        verify(resolver, times(1)).getSealedSupplier();

        // Verify that the set retained the same supplier instance
        // The SealableNavigableSet stores the supplier in a private field named "sealedSupplier"
        java.lang.reflect.Field supplierField = SealableNavigableSet.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object fieldValue = supplierField.get(set);
        assertSame("SealableNavigableSet should retain the resolver's supplier",
                sealedSupplier, fieldValue);
    }
}
