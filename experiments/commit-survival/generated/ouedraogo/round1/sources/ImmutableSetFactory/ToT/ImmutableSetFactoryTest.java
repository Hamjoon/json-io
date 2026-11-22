package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ImmutableSetFactoryTest {

    /**
     * Minimal concrete Resolver implementation required for testing.
     * All abstract methods are given no‑op implementations because they are
     * not exercised by {@link ImmutableSetFactory#newInstance(Class, JsonObject, Resolver)}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier sealedSupplier;

        TestResolver(SealedSupplier sealedSupplier) {
            // The protected Resolver constructor requires three arguments.
            // We can safely pass null for the parameters that are not used
            // by the methods we override for this test.
            super(null, null, null);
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
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // no‑op
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return sealedSupplier;
        }
    }

    /**
     * A very small {@link SealedSupplier} implementation that always reports
     * the set as *not* sealed.  The concrete behaviour of the supplier is not
     * relevant for the tests – we only need an instance to pass to the
     * {@link SealableSet} constructor.
     */
    private static class AlwaysUnsealedSupplier implements SealedSupplier {
        @Override
        public boolean isSealed() {
            return false;
        }
    }

    /**
     * Typical use‑case: the factory should create a fresh, empty {@link SealableSet}
     * that uses the supplied {@link SealedSupplier}.
     */
    @Test
    public void testNewInstanceCreatesSealableSet() {
        ImmutableSetFactory factory = new ImmutableSetFactory();
        JsonObject dummyJson = new JsonObject(); // content is irrelevant for this factory
        Resolver resolver = new TestResolver(new AlwaysUnsealedSupplier());

        Object result = factory.newInstance(Set.class, dummyJson, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableSet", result instanceof SealableSet);

        @SuppressWarnings("unchecked")
        SealableSet<Object> set = (SealableSet<Object>) result;
        assertTrue("Newly created set must be empty", set.isEmpty());
        assertEquals("Size of a new set must be 0", 0, set.size());
    }

    /**
     * Edge case: calling the factory repeatedly must yield distinct set instances.
     */
    @Test
    public void testNewInstanceReturnsDistinctInstances() {
        ImmutableSetFactory factory = new ImmutableSetFactory();
        JsonObject dummyJson = new JsonObject();
        Resolver resolver = new TestResolver(new AlwaysUnsealedSupplier());

        Object first = factory.newInstance(Set.class, dummyJson, resolver);
        Object second = factory.newInstance(Set.class, dummyJson, resolver);

        assertNotSame("Each call should produce a new SealableSet instance", first, second);
        assertTrue(first instanceof SealableSet);
        assertTrue(second instanceof SealableSet);
    }

    /**
     * Error scenario: passing a {@code null} resolver must result in a
     * {@link NullPointerException} because the factory dereferences the resolver
     * to obtain the {@link SealedSupplier}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        ImmutableSetFactory factory = new ImmutableSetFactory();
        JsonObject dummyJson = new JsonObject();

        // This call is expected to throw NPE
        factory.newInstance(Set.class, dummyJson, null);
    }
}
