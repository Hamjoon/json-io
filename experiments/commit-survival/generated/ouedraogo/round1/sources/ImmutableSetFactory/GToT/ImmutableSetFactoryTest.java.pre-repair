package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableSet;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ImmutableSetFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation – a {@link SealableSet} is created.</li>
 *   <li>Behaviour when {@code null} arguments are supplied.</li>
 *   <li>Behaviour when the {@link Resolver} supplies a {@code null} {@link SealedSupplier}.</li>
 * </ul>
 */
public class ImmutableSetFactoryTest {

    /**
     * Minimal concrete {@link Resolver} implementation used by the tests.
     * All abstract methods are given no‑op implementations because they are
     * not exercised by {@link ImmutableSetFactory#newInstance}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        /** Build a resolver that returns the supplied {@link SealedSupplier}. */
        TestResolver(SealedSupplier supplier) {
            // The super‑constructor arguments are not required for the behaviour we test,
            // therefore we pass {@code null} for all of them.
            super(null, null, null);
            this.supplier = supplier;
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
            return supplier;
        }
    }

    /** Helper that creates a simple {@link SealedSupplier} returning a fresh {@link HashSet}. */
    private static SealedSupplier simpleSupplier() {
        // The actual signature of SealedSupplier in the library is a functional interface
        // with a single method returning a Set.  Using a lambda works for any single‑method
        // interface and compiles against the library version used in the tests.
        return () -> new HashSet<>();
    }

    /** The factory instance under test. */
    private final ImmutableSetFactory factory = new ImmutableSetFactory();

    /* -------------------------------------------------------------
     *  Normal (happy‑path) tests
     * ------------------------------------------------------------- */

    @Test
    public void newInstanceCreatesSealableSet() {
        Resolver resolver = new TestResolver(simpleSupplier());
        JsonObject json = new JsonObject();               // empty JSON object – content is irrelevant
        Object result = factory.newInstance(Set.class, json, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be a SealableSet", result instanceof SealableSet);
    }

    @Test
    public void newInstanceIgnoresClassArgument() {
        Resolver resolver = new TestResolver(simpleSupplier());
        JsonObject json = new JsonObject();

        // Pass a completely unrelated class (String) – the factory must still succeed.
        Object result = factory.newInstance(String.class, json, resolver);
        assertTrue(result instanceof SealableSet);
    }

    @Test
    public void newInstanceIgnoresJsonObjectArgument() {
        Resolver resolver = new TestResolver(simpleSupplier());

        // Pass a JsonObject that pretends to contain data – it is not used.
        JsonObject json = new JsonObject();
        json.put("dummy", "value");

        Object result = factory.newInstance(Set.class, json, resolver);
        assertTrue(result instanceof SealableSet);
    }

    /* -------------------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void newInstanceThrowsWhenResolverIsNull() {
        JsonObject json = new JsonObject();
        // resolver is null → the call to resolver.getSealedSupplier() must NPE
        factory.newInstance(Set.class, json, null);
    }

    @Test(expected = NullPointerException.class)
    public void newInstanceThrowsWhenResolverSuppliesNullSupplier() {
        // Resolver that returns null for getSealedSupplier()
        Resolver resolver = new TestResolver(null);
        JsonObject json = new JsonObject();

        // The SealableSet constructor will receive a null argument and NPE.
        factory.newInstance(Set.class, json, resolver);
    }

    @Test
    public void newInstanceAcceptsNullClassAndJsonObject() {
        // Both class and jsonObject are null – they are not used inside the method.
        Resolver resolver = new TestResolver(simpleSupplier());
        Object result = factory.newInstance(null, null, resolver);
        assertTrue("Result must still be a SealableSet when class and json are null",
                result instanceof SealableSet);
    }
}
