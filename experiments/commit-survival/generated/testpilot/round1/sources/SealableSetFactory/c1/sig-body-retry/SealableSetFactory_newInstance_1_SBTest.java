package com.cedarsoftware.io.factory;

import com.cedarsoftware.util.SalableSet;               // corrected import
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;            // the type returned by Resolver#getSealedSupplier()
import org.junit.Test;
import java.util.Set;
import java.util.HashSet;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link SealableSetFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class SealableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange: create a mock SealedSupplier that returns a fresh HashSet each time
        @SuppressWarnings("unchecked")
        SealedSupplier<Set<Object>> mockSupplier = (SealedSupplier<Set<Object>>) Mockito.mock(SealedSupplier.class);
        Mockito.when(mockSupplier.get()).thenAnswer(invocation -> new HashSet<>());

        // Arrange: mock Resolver to return the mock SealedSupplier
        Resolver mockResolver = Mockito.mock(Resolver.class);
        Mockito.when(mockResolver.getSealedSupplier()).thenReturn(mockSupplier);

        // Act: invoke the factory method
        SealableSetFactory factory = new SealableSetFactory();
        Object result = factory.newInstance(Set.class, new JsonObject(), mockResolver);

        // Assert: result is a SealableSet
        assertThat(result, instanceOf(SalableSet.class));
        @SuppressWarnings("unchecked")
        Set<Object> sealableSet = (Set<Object>) result;

        // The underlying Set should be created lazily; adding an element triggers supplier.get()
        sealableSet.add("test-element");

        // Verify that the supplier was invoked at least once
        Mockito.verify(mockSupplier, Mockito.atLeastOnce()).get();

        // Verify that the element was actually stored
        assertTrue(sealableSet.contains("test-element"));
    }
}
