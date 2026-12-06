package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableListFactoryTest {

    /* -------------------------------------------------------------
       1. PUBLIC METHOD SIGNATURES (for reference)
       -------------------------------------------------------------
       public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
       (inherited default methods from JsonReader.ClassFactory are not overridden)
    */

    /* -------------------------------------------------------------
       2. BASIC FUNCTIONALITY TEST
       ------------------------------------------------------------- */
    @Test
    public void testNewInstanceCreatesSealableList() {
        SealableListFactory factory = new SealableListFactory();
        JsonObject dummyJson = new JsonObject();          // not used by the method
        Resolver resolver = new TestResolver();           // returns a null sealed supplier

        Object result = factory.newInstance(Object.class, dummyJson, resolver);

        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be a SealableList", result instanceof SealableList);
        SealableList<?> list = (SealableList<?>) result;
        assertTrue("Newly created list must be empty", list.isEmpty());
    }

    /* -------------------------------------------------------------
       3. EDGE‑CASE / EXCEPTION TESTS
       ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceNullResolverThrowsNPE() {
        SealableListFactory factory = new SealableListFactory();
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    @Test
    public void testNewInstanceNullJsonObject() {
        SealableListFactory factory = new SealableListFactory();
        Resolver resolver = new TestResolver();

        Object result = factory.newInstance(String.class, null, resolver);
        assertNotNull(result);
        assertTrue(result instanceof SealableList);
    }

    @Test
    public void testNewInstanceNullClassArgument() {
        SealableListFactory factory = new SealableListFactory();
        Resolver resolver = new TestResolver();

        Object result = factory.newInstance(null, new JsonObject(), resolver);
        assertNotNull(result);
        assertTrue(result instanceof SealableList);
    }

    @Test
    public void testNewInstanceWithNonNullSealedSupplier() {
        SealableListFactory factory = new SealableListFactory();
        Resolver resolver = new TestResolverWithSupplier();

        Object result = factory.newInstance(Object.class, new JsonObject(), resolver);
        assertNotNull(result);
        assertTrue(result instanceof SealableList);
    }

    /* -------------------------------------------------------------
       4. HELPER CLASSES – minimal concrete Resolver implementations
       ------------------------------------------------------------- */
    /**
     * Minimal concrete Resolver – all abstract methods receive empty bodies.
     * getSealedSupplier() returns null.
     */
    private static class TestResolver extends Resolver {
        TestResolver() {
            super(null, null, null);
        }

        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}

        @Override public SealedSupplier getSealedSupplier() {
            return null;
        }
    }

    /**
     * Resolver that supplies a concrete (non‑null) SealedSupplier.
     * The anonymous SealedSupplier implementation simply returns a new Object.
     * Adjust the method name if the real SealedSupplier interface differs.
     */
    private static class TestResolverWithSupplier extends Resolver {
        private final SealedSupplier supplier = new SealedSupplier() {
            @Override public Object get() { return new Object(); }
        };

        TestResolverWithSupplier() {
            super(null, null, null);
        }

        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}

        @Override public SealedSupplier getSealedSupplier() {
            return supplier;
        }
    }
}
