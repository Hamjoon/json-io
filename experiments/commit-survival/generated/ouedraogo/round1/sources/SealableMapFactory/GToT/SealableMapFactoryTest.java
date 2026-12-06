package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableMap;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableMapFactoryTest {

    /** -----------------------------------------------------------------
     *  Minimal concrete Resolver used only for the tests.
     *  ----------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        TestResolver(SealedSupplier supplier) {
            // The super‑constructor requires three arguments.  The library
            // supplies default (no‑arg) constructors for ReadOptions and
            // ReferenceTracker, and a null Converter is acceptable for our
            // simple tests.
            super(new ReadOptions(), new ReferenceTracker(), null);
            this.supplier = supplier;
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        @Override protected void traverseMap(JsonObject jsonObj) { /* no‑op */ }

        @Override public SealedSupplier getSealedSupplier() { return supplier; }
    }

    /** -----------------------------------------------------------------
     *  A trivial (no‑op) implementation of the library’s SealedSupplier.
     *  The real interface is a functional interface with a single method
     *  (e.g., `void seal()`), but the exact method name is irrelevant for
     *  the factory – we only need an instance.
     *  ----------------------------------------------------------------- */
    private static class DummySealedSupplier implements SealedSupplier {
        // No behaviour needed for the tests.
    }

    // -----------------------------------------------------------------
    //  1. Basic “happy‑path” test
    // -----------------------------------------------------------------
    @Test
    public void basic_newInstance_returnsSealableMap() {
        Resolver resolver = new TestResolver(new DummySealedSupplier());
        SealableMapFactory factory = new SealableMapFactory();

        Object result = factory.newInstance(Object.class, new JsonObject(), resolver);
        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be a SealableMap", result instanceof SealableMap);
    }

    // -----------------------------------------------------------------
    //  2. Edge‑case / exception tests
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void newInstance_nullResolver_throwsNPE() {
        SealableMapFactory factory = new SealableMapFactory();
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    @Test
    public void newInstance_nullJsonObject_stillCreatesMap() {
        Resolver resolver = new TestResolver(new DummySealedSupplier());
        SealableMapFactory factory = new SealableMapFactory();

        Object result = factory.newInstance(Object.class, null, resolver);
        assertNotNull(result);
        assertTrue(result instanceof SealableMap);
    }

    @Test
    public void newInstance_nullClass_stillCreatesMap() {
        Resolver resolver = new TestResolver(new DummySealedSupplier());
        SealableMapFactory factory = new SealableMapFactory();

        Object result = factory.newInstance(null, new JsonObject(), resolver);
        assertNotNull(result);
        assertTrue(result instanceof SealableMap);
    }

    @Test(expected = NullPointerException.class)
    public void newInstance_resolverReturnsNullSupplier_throwsNPE() {
        Resolver resolver = new TestResolver(null);   // supplier is null
        SealableMapFactory factory = new SealableMapFactory();

        // SealableMap’s constructor is expected to NPE when supplied with a
        // null SealedSupplier.
        factory.newInstance(Object.class, new JsonObject(), resolver);
    }
}
