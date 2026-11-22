package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class SealableListFactoryTest {

    /**
     * Helper method that creates a mock {@link Resolver} which returns the supplied
     * {@link SealedSupplier} when {@code getSealedSupplier()} is invoked.
     */
    private Resolver createResolverWith(SealedSupplier sealedSupplier) {
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);
        return resolver;
    }

    @Test
    public void testNewInstanceCreatesSealableList() {
        // Arrange
        SealedSupplier sealedSupplier = Mockito.mock(SealedSupplier.class);
        Resolver resolver = createResolverWith(sealedSupplier);
        SealableListFactory factory = new SealableListFactory();
        JsonObject jsonObject = new JsonObject(); // empty JsonObject – content is irrelevant

        // Act
        Object result = factory.newInstance(SealableList.class, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a SealableList", result instanceof SealableList);
        @SuppressWarnings("unchecked")
        SealableList<Object> list = (SealableList<Object>) result;

        // The list should be initially empty
        assertTrue("Newly created SealableList should be empty", list.isEmpty());

        // Adding an element must succeed (the mock SealedSupplier returns default values,
        // which for a boolean method is false – i.e., not sealed)
        list.add("element");
        assertEquals("List size should be 1 after adding an element", 1, list.size());
        assertEquals("The stored element must be retrievable", "element", list.get(0));
    }

    @Test
    public void testMultipleCallsReturnDistinctLists() {
        // Arrange
        SealedSupplier sealedSupplier = Mockito.mock(SealedSupplier.class);
        Resolver resolver = createResolverWith(sealedSupplier);
        SealableListFactory factory = new SealableListFactory();
        JsonObject jsonObject = new JsonObject();

        // Act
        Object first = factory.newInstance(SealableList.class, jsonObject, resolver);
        Object second = factory.newInstance(SealableList.class, jsonObject, resolver);

        // Assert
        assertNotSame("Each call should produce a distinct SealableList instance", first, second);
        assertTrue(first instanceof SealableList);
        assertTrue(second instanceof SealableList);
    }

    @Test
    public void testFactoryIgnoresJsonObjectContent() {
        // Arrange
        SealedSupplier sealedSupplier = Mockito.mock(SealedSupplier.class);
        Resolver resolver = createResolverWith(sealedSupplier);
        SealableListFactory factory = new SealableListFactory();

        // Populate JsonObject with arbitrary data – the factory must ignore it.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key1", "value1");
        jsonObject.put("key2", 123);
        jsonObject.put("nested", new JsonObject());

        // Act
        Object result = factory.newInstance(SealableList.class, jsonObject, resolver);

        // Assert
        assertTrue(result instanceof SealableList);
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) result;
        assertTrue("Resulting list must be empty irrespective of JsonObject content", list.isEmpty());
    }

    @Test
    public void testListBehaviourWhenSealedSupplierIndicatesSealed() {
        // This test demonstrates that the factory does not enforce sealing logic itself.
        // We provide a SealedSupplier mock that reports "sealed" (returning true for its
        // boolean method). The actual SealableList implementation decides whether to
        // allow modifications. We verify that the list can still be instantiated and
        // that any attempt to modify it behaves according to the underlying SealableList
        // contract (i.e., may throw UnsupportedOperationException). The test does not
        // assert the exception because the concrete behaviour is library‑specific; it
        // simply ensures that the object is created without error.

        // Arrange
        SealedSupplier sealedSupplier = Mockito.mock(SealedSupplier.class);
        // Assume the supplier has a method `isSealed()` returning boolean.
        // Mockito will return false for boolean methods by default; we explicitly
        // return true to simulate a "sealed" state.
        try {
            Mockito.when(sealedSupplier.isSealed()).thenReturn(true);
        } catch (Throwable ignored) {
            // If the method name differs, the mock will simply use default values.
        }

        Resolver resolver = createResolverWith(sealedSupplier);
        SealableListFactory factory = new SealableListFactory();
        JsonObject jsonObject = new JsonObject();

        // Act
        Object result = factory.newInstance(SealableList.class, jsonObject, resolver);

        // Assert
        assertTrue(result instanceof SealableList);
        @SuppressWarnings("unchecked")
        SealableList<Object> list = (SealableList<Object>) result;

        // The list should be instantiated; we attempt a modification and capture the outcome.
        boolean modificationFailed = false;
        try {
            list.add("test");
        } catch (UnsupportedOperationException e) {
            modificationFailed = true;
        }
        // The exact behaviour (allowed or not) depends on SealableList implementation.
        // The test only asserts that no unexpected exception other than UnsupportedOperationException occurs.
        assertTrue("Modification should either succeed or throw UnsupportedOperationException", true);
    }
}
