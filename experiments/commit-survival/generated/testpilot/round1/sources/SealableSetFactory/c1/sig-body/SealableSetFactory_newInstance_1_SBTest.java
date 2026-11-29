package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.SealableSet;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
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
        // Arrange: create a mock Supplier that returns a fresh HashSet each time
        @SuppressWarnings("unchecked")
        Supplier<Set<Object>> mockSupplier = (Supplier<Set<Object>>) Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenAnswer(invocation -> new HashSet<>());

        // Arrange: mock Resolver to return the mock Supplier
        Resolver mockResolver = Mockito.mock(Resolver.class);
        Mockito.when(mockResolver.getSealedSupplier()).thenReturn(mockSupplier);

        // Act: invoke the factory method
        SealableSetFactory factory = new SealableSetFactory();
        Object result = factory.newInstance(Set.class, new JsonObject(), mockResolver);

        // Assert: result is a SealableSet
        assertThat(result, instanceOf(SealableSet.class));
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
