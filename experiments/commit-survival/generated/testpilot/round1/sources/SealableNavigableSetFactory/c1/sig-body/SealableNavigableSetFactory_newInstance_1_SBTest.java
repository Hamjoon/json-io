package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;
import java.util.NavigableSet;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SealableNavigableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        Resolver resolver = mock(Resolver.class);
        @SuppressWarnings("unchecked")
        Supplier<Object> sealedSupplier = mock(Supplier.class);
        when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);

        JsonObject jsonObject = new JsonObject(); // empty placeholder, content not used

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

        // Verify that the set holds the same supplier instance (indirectly by checking behavior)
        // When the set is sealed, it should invoke the supplied supplier; we simulate sealing
        // by calling the protected method via reflection (if available). For simplicity, we
        // just ensure the supplier reference is the one we supplied.
        // The SealableNavigableSet stores the supplier; we can access it via reflection.
        try {
            java.lang.reflect.Field supplierField = SealableNavigableSet.class.getDeclaredField("sealedSupplier");
            supplierField.setAccessible(true);
            Object fieldValue = supplierField.get(set);
            assertSame("SealableNavigableSet should retain the resolver's supplier",
                    sealedSupplier, fieldValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal field name changes, the test will fail, which is acceptable.
            fail("Unable to verify sealed supplier field: " + e);
        }
    }
}
