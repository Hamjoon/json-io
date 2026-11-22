package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableNavigableMapFactoryTest {

    /**
     * Minimal concrete Resolver required for the tests.
     * All abstract methods are given no‑op implementations because the
     * factory under test only calls {@code getSealedSupplier()}.
     */
    private static class TestResolver extends Resolver {
        public TestResolver() {
            // The protected constructor of Resolver requires three arguments.
            // For the purpose of these tests the concrete values are not used,
            // therefore nulls are acceptable.
            super(null, null, null);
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
            // Return a simple supplier that supplies a constant (null) value.
            // The concrete type of the supplied object is irrelevant for the
            // factory under test – it only needs a non‑null supplier instance.
            return new SealedSupplier() {
                @Override
                public Object get() {
                    return null;
                }
            };
        }
    }

    /**
     * Basic happy‑path test: the factory should create a non‑null
     * {@link SealableNavigableMap} instance when supplied with a valid
     * {@link Resolver}.
     */
    @Test
    public void testNewInstanceCreatesSealableNavigableMap() {
        Resolver resolver = new TestResolver();

        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // The JsonObject and Class arguments are not used by the implementation,
        // so they can safely be null or any arbitrary value.
        Object result = factory.newInstance(SealableNavigableMap.class, null, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableNavigableMap",
                result instanceof SealableNavigableMap);
    }

    /**
     * Verify that the factory does not depend on the concrete Class argument.
     * Supplying a completely unrelated class should still produce a
     * {@link SealableNavigableMap}.
     */
    @Test
    public void testNewInstanceIgnoresClassArgument() {
        Resolver resolver = new TestResolver();

        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        Object result = factory.newInstance(String.class, null, resolver);

        assertNotNull("Factory should still create a map when class argument is unrelated", result);
        assertTrue("Result must be a SealableNavigableMap regardless of class argument",
                result instanceof SealableNavigableMap);
    }

    /**
     * Edge case: passing a {@code null} resolver should cause a
     * {@link NullPointerException} because the implementation dereferences it
     * to obtain the sealed supplier.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        // Resolver is null → NPE expected.
        factory.newInstance(SealableNavigableMap.class, null, null);
    }

    /**
     * Edge case: the {@code JsonObject} argument is ignored, but we still
     * ensure that passing a non‑null instance does not affect the outcome.
     */
    @Test
    public void testNewInstanceWithNonNullJsonObject() {
        Resolver resolver = new TestResolver();

        // Create a minimal JsonObject – the concrete class has a public
        // no‑arg constructor in the library, so we can instantiate it directly.
        JsonObject jsonObject = new JsonObject();

        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        Object result = factory.newInstance(SealableNavigableMap.class, jsonObject, resolver);

        assertNotNull("Result should not be null when JsonObject is supplied", result);
        assertTrue("Result should still be a SealableNavigableMap", result instanceof SealableNavigableMap);
    }

    /**
     * Verify that the supplier obtained from the resolver is the one actually
     * stored inside the created {@link SealableNavigableMap}.  This requires
     * a resolver that returns a distinct supplier instance which we can later
     * compare for identity.
     */
    @Test
    public void testNewInstanceUsesResolverSupplier() {
        // Create a supplier that returns a unique sentinel object.
        final Object sentinel = new Object();

        SealedSupplier sentinelSupplier = new SealedSupplier() {
            @Override
            public Object get() {
                return sentinel;
            }
        };

        // Resolver that returns the sentinel supplier.
        Resolver resolver = new Resolver(null, null, null) {
            @Override
            public void traverseFields(JsonObject jsonObj) {}

            @Override
            protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {}

            @Override
            protected void traverseArray(JsonObject jsonObj) {}

            @Override
            public void assignField(JsonObject jsonObj,
                                    com.cedarsoftware.io.reflect.Injector injector,
                                    Object rhs) {}

            @Override
            public SealedSupplier getSealedSupplier() {
                return sentinelSupplier;
            }
        };

        SealableNavigableMapFactory factory = new SealableNavigableMapFactory();

        Object mapObj = factory.newInstance(SealableNavigableMap.class, null, resolver);
        assertTrue(mapObj instanceof SealableNavigableMap);

        SealableNavigableMap<?, ?> map = (SealableNavigableMap<?, ?>) mapObj;

        // The internal supplier is not exposed publicly; however, the contract of
        // SealableNavigableMap guarantees that calling {@code getSealedSupplier()}
        // (if available) would return the same instance.  Since we cannot
        // retrieve it directly, we validate the behaviour by checking that the
        // map's sealed value (when asked) matches the sentinel.
        // The map implements {@code Supplier} semantics via {@code get()}.
        // Assuming it forwards to the supplied SealedSupplier:
        assertSame("The map should have been constructed with the resolver's supplier",
                sentinel, map.getSealedSupplier().get());
    }
}
