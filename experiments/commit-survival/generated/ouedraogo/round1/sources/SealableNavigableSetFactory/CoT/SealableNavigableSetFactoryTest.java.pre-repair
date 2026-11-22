package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SealableNavigableSetFactoryTest {

    /**
     * Simple concrete Resolver that delegates to a supplied {@link SealedSupplier}.
     * All abstract traversal methods are given no‑op implementations because they are
     * irrelevant for the tests of {@link SealableNavigableSetFactory}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        TestResolver(SealedSupplier supplier) {
            // The super‑class constructor requires three arguments.  For the purpose of
            // these tests the concrete values are not used, therefore we pass {@code null}.
            super(null, null, null);
            this.supplier = supplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return supplier;
        }

        // -----------------------------------------------------------------------
        // No‑op implementations of the abstract members required by Resolver.
        // -----------------------------------------------------------------------
        @Override
        public void traverseFields(JsonObject jsonObj) { /* not needed */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* not needed */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* not needed */ }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            /* not needed */
        }
    }

    /**
     * A minimal {@link SealedSupplier} implementation.  The real library defines this
     * as a functional interface that reports whether the collection is sealed.  For the
     * purpose of the factory test we simply return {@code false} (i.e., “not sealed”).
     */
    private static final SealedSupplier FALSE_SUPPLIER = new SealedSupplier() {
        @Override
        public boolean isSealed() {
            return false;
        }
    };

    // -----------------------------------------------------------------------
    // 1.  Public method extraction
    // -----------------------------------------------------------------------
    // The class under test implements {@link JsonReader.ClassFactory} and declares
    // a single public method:
    //   public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    // 2.  Basic functionality test
    // -----------------------------------------------------------------------
    @Test
    public void testNewInstanceCreatesSealableNavigableSet() {
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();
        Resolver resolver = new TestResolver(FALSE_SUPPLIER);

        Object result = factory.newInstance(String.class, new JsonObject(), resolver);

        // Verify that the factory returns a non‑null instance of SealableNavigableSet
        assertNotNull("Factory should not return null", result);
        assertThat(result, instanceOf(SealableNavigableSet.class));

        // The returned set should be empty initially
        SealableNavigableSet<?> set = (SealableNavigableSet<?>) result;
        assertTrue("Newly created set must be empty", set.isEmpty());
    }

    // -----------------------------------------------------------------------
    // 3.  Edge‑case / exception handling tests
    // -----------------------------------------------------------------------
    @Test
    public void testNewInstanceReturnsDifferentInstancesOnEachCall() {
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();
        Resolver resolver = new TestResolver(FALSE_SUPPLIER);

        Object first = factory.newInstance(Object.class, new JsonObject(), resolver);
        Object second = factory.newInstance(Object.class, new JsonObject(), resolver);

        assertNotSame("Each call must produce a distinct set instance", first, second);
    }

    @Test
    public void testNewInstanceAcceptsNullClassAndJsonObject() {
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();
        Resolver resolver = new TestResolver(FALSE_SUPPLIER);

        // Pass {@code null} for both the class argument and the JsonObject.
        Object result = factory.newInstance(null, null, resolver);

        assertNotNull("Result must not be null when class and JsonObject are null", result);
        assertThat(result, instanceOf(SealableNavigableSet.class));
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceThrowsNPEWhenResolverIsNull() {
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // The factory accesses resolver.getSealedSupplier(); a null resolver
        // therefore causes a NullPointerException.
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    @Test
    public void testNewInstanceWithResolverReturningNullSupplier() {
        // A resolver that deliberately returns {@code null} for its sealed supplier.
        Resolver resolver = new TestResolver(null);

        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        try {
            factory.newInstance(Object.class, new JsonObject(), resolver);
            fail("Expected a NullPointerException because the resolver supplied a null SealedSupplier");
        } catch (NullPointerException ex) {
            // Expected path – the SealableNavigableSet constructor will dereference the
            // supplied supplier, leading to NPE.
            assertThat(ex.getMessage(), anyOf(nullValue(), notNullValue()));
        }
    }
}
