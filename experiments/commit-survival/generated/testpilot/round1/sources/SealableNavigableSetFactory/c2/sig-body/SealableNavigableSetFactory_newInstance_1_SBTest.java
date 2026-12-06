package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SealableNavigableSetFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange – mock a Resolver that supplies a fresh TreeSet
        Resolver resolver = Mockito.mock(Resolver.class);
        Supplier<NavigableSet<Object>> supplier = TreeSet::new;
        Mockito.when(resolver.getSealedSupplier()).thenReturn(supplier);

        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act – invoke the method under test (the JsonObject argument is not used)
        Object result = factory.newInstance(NavigableSet.class, null, resolver);

        // Assert – result must be a SealableNavigableSet and the resolver must have been consulted
        assertNotNull("Factory returned null", result);
        assertTrue("Result is not a SealableNavigableSet",
                result instanceof SealableNavigableSet);
        Mockito.verify(resolver).getSealedSupplier();

        // Further behavioural checks – the set should behave like a normal NavigableSet
        @SuppressWarnings("unchecked")
        SealableNavigableSet<Object> sealableSet = (SealableNavigableSet<Object>) result;
        assertTrue("New set should be empty", sealableSet.isEmpty());

        sealableSet.add("b");
        sealableSet.add("a");
        assertEquals("Set should contain two elements", 2, sealableSet.size());

        // Verify natural ordering (TreeSet ordering) is respected
        assertEquals("First element should be 'a' (sorted order)", "a", sealableSet.iterator().next());
    }
}
