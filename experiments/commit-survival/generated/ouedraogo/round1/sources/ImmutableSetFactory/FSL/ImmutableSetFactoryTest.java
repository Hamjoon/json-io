package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ImmutableSetFactoryTest {

    /**
     * Minimal concrete Resolver implementation needed for the tests.
     * All abstract methods are implemented as no‑ops because they are not exercised
     * by {@link ImmutableSetFactory#newInstance}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier sealedSupplier;

        TestResolver(SealedSupplier sealedSupplier) {
            // The protected Resolver constructor requires three arguments.
            // We can safely pass {@code null} for {@code ReferenceTracker} and {@code Converter}
            // because the abstract methods that would use them are never called in this test.
            super(new ReadOptions(), null, null);
            this.sealedSupplier = sealedSupplier;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // no‑op
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return sealedSupplier;
        }
    }

    /**
     * A {@link SealedSupplier} that always returns a fresh {@link HashSet}.
     * The supplier is deliberately simple so that we can verify that the
     * {@link SealableSet} created by the factory is backed by a mutable set.
     */
    private static class HashSetSupplier implements SealedSupplier {
        @Override
        public Object get() {
            return new HashSet<>();
        }
    }

    @Test
    public void testNewInstanceCreatesSealableSet() {
        // Arrange
        ImmutableSetFactory factory = new ImmutableSetFactory();
        SealedSupplier supplier = new HashSetSupplier();
        Resolver resolver = new TestResolver(supplier);
        JsonObject dummyJson = new JsonObject(); // the content of the JsonObject is irrelevant for this test

        // Act
        Object result = factory.newInstance(Set.class, dummyJson, resolver);

        // Assert
        assertNotNull("Factory should never return null", result);
        assertTrue("Result must be a SealableSet", result instanceof SealableSet);
        @SuppressWarnings("unchecked")
        SealableSet<Object> sealableSet = (SealableSet<Object>) result;

        // The newly created set should be empty
        assertTrue("SealableSet should start empty", sealableSet.isEmpty());

        // Adding an element must succeed (the set is not sealed yet)
        sealableSet.add("testElement");
        assertEquals("SealableSet should contain the added element", 1, sealableSet.size());
        assertTrue("SealableSet must contain the inserted value", sealableSet.contains("testElement"));
    }

    @Test
    public void testNewInstanceUsesResolverSuppliedSet() {
        // Arrange
        ImmutableSetFactory factory = new ImmutableSetFactory();

        // Create a supplier that returns a pre‑populated set so we can see that the
        // SealableSet is built on top of it.
        final Set<String> backingSet = new HashSet<>();
        backingSet.add("preexisting");
        SealedSupplier supplier = new SealedSupplier() {
            @Override
            public Object get() {
                return backingSet;
            }
        };
        Resolver resolver = new TestResolver(supplier);
        JsonObject dummyJson = new JsonObject();

        // Act
        @SuppressWarnings("unchecked")
        SealableSet<String> sealableSet = (SealableSet<String>) factory.newInstance(Set.class, dummyJson, resolver);

        // Assert
        // The SealableSet should reflect the content of the backing set supplied by the resolver.
        assertTrue("SealableSet should contain the element supplied by the resolver", sealableSet.contains("preexisting"));
        assertEquals("SealableSet size should match backing set size", backingSet.size(), sealableSet.size());

        // Mutating the SealableSet must also mutate the original backing set because they share the same reference.
        sealableSet.add("newElement");
        assertTrue("Backing set must reflect changes made via SealableSet", backingSet.contains("newElement"));
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceThrowsWhenResolverIsNull() {
        // Arrange
        ImmutableSetFactory factory = new ImmutableSetFactory();
        JsonObject dummyJson = new JsonObject();

        // Act
        factory.newInstance(Set.class, dummyJson, null);
        // Expect NPE from resolver.getSealedSupplier()
    }

    @Test
    public void testFactoryImplementsClassFactoryInterfaceMethods() {
        // The ClassFactory interface defines default methods.
        // We verify that ImmutableSetFactory inherits those defaults without throwing.
        ImmutableSetFactory factory = new ImmutableSetFactory();

        // The default methods are not abstract; they should simply return their defaults.
        // No explicit contract is defined, but the calls must not raise exceptions.
        assertFalse("Default isObjectFinal should be false", factory.isObjectFinal());

        // gatherRemainingValues is a default no‑op; calling it should succeed.
        // We pass dummy arguments that satisfy the signature.
        factory.gatherRemainingValues(
                new TestResolver(new HashSetSupplier()),
                new JsonObject(),
                java.util.Collections.emptyList(),
                java.util.Collections.emptySet()
        );
    }
}
