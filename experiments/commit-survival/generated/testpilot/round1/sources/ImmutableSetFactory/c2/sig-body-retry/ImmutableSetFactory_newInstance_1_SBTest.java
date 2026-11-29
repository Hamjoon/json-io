package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableSet;
import com.cedarsoftware.util.SealedSupplier;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ImmutableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        ImmutableSetFactory factory = new ImmutableSetFactory();
        Resolver resolver = Mockito.mock(Resolver.class);

        // The Resolver expects a SealedSupplier, not a plain Supplier
        SealedSupplier<Set<Object>> sealedSupplier = () -> new HashSet<>();
        Mockito.when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);

        JsonObject jObj = new JsonObject(); // the factory does not use this value

        // Act
        Object result = factory.newInstance(Set.class, jObj, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a SealableSet", result instanceof SealableSet);
        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;

        // The set should be initially empty
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Adding an element should work (verifies the supplied mutable Set is used)
        String element = "test-element";
        assertTrue("Adding an element should succeed", set.add(element));
        assertTrue("Set should contain the added element", set.contains(element));

        // Verify that the resolver's supplier was actually requested
        Mockito.verify(resolver).getSealedSupplier();
    }
}
