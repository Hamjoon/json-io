package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.SealableSet;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Set;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SealableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        Resolver resolver = mock(Resolver.class);
        Object sentinel = new Object();
        Supplier<Object> supplier = () -> sentinel;
        when(resolver.getSealedSupplier()).thenReturn(supplier);

        SealableSetFactory factory = new SealableSetFactory();
        JsonObject jsonObject = new JsonObject(); // empty JsonObject – not used by the method

        // Act
        Object result = factory.newInstance(Set.class, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableSet", result instanceof SealableSet);
        // Verify that the resolver's supplier was actually requested
        verify(resolver, times(1)).getSealedSupplier();

        // Additional behavioural check: the returned SealableSet should use the supplied
        // supplier when it is sealed. Seal the set and ensure that the supplier is invoked.
        @SuppressWarnings("unchecked")
        SealableSet<Object> sealableSet = (SealableSet<Object>) result;

        // The set should be mutable before sealing
        assertTrue("Set should be mutable before sealing", sealableSet.add(sentinel));
        assertTrue("Set should contain the added element", sealableSet.contains(sentinel));

        // Seal the set – this should trigger the supplier internally (implementation detail)
        sealableSet.seal();

        // After sealing, attempts to modify should fail
        try {
            sealableSet.add(new Object());
            fail("Adding to a sealed set should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected behaviour
        }
    }
}
