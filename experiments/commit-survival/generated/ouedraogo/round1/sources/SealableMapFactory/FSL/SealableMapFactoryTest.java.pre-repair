package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link SealableMapFactory}.
 *
 * The tests focus on the contract of {@link SealableMapFactory#newInstance(Class, JsonObject, Resolver)}:
 * <ul>
 *   <li>The method must return a new {@link SealableMap} instance.</li>
 *   <li>The returned map must be created with the {@link SealedSupplier} supplied by the {@link Resolver}.</li>
 *   <li>Repeated calls must produce distinct map instances.</li>
 *   <li>The method must tolerate {@code null} values for the {@code Class} and {@code JsonObject} arguments.</li>
 * </ul>
 *
 * Because {@link Resolver} is abstract, a minimal concrete subclass is provided for the tests.
 */
public class SealableMapFactoryTest {

    /**
     * Minimal concrete {@link Resolver} implementation that allows us to inject a {@link SealedSupplier}.
     * All abstract methods are given no‑op implementations because they are irrelevant for the
     * {@code SealableMapFactory} tests.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier sealedSupplier;

        TestResolver(SealedSupplier sealedSupplier) {
            // The protected constructor of Resolver accepts three arguments; for the purpose of this
            // test we pass {@code null} for all of them because the implementation under test does not
            // use any of those fields.
            super(null, null, null);
            this.sealedSupplier = sealedSupplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return sealedSupplier;
        }

        // -----------------------------------------------------------------------
        // The following abstract methods are not exercised by the factory under test.
        // They are implemented with empty bodies to satisfy the compiler.
        // -----------------------------------------------------------------------
        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) { /* no‑op */ }
    }

    /**
     * Simple {@link SealedSupplier} implementation that always returns {@code false}.
     * The concrete type of {@code SealedSupplier} is not part of the public API we need to
     * interact with, but a functional interface is sufficient for the test.
     */
    private static class AlwaysUnsealedSupplier implements SealedSupplier {
        @Override
        public boolean isSealed() {
            return false;
        }
    }

    /**
     * Verify that {@code newInstance} returns a non‑null {@link SealableMap} and that the map
     * is initially empty.
     */
    @Test
    public void testNewInstanceCreatesEmptySealableMap() {
        SealableMapFactory factory = new SealableMapFactory();
        SealedSupplier supplier = new AlwaysUnsealedSupplier();
        Resolver resolver = new TestResolver(supplier);

        // The class and JsonObject parameters are not used by the factory, so we can pass null.
        Object result = factory.newInstance(null, null, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableMap", result instanceof SealableMap);

        @SuppressWarnings("unchecked")
        SealableMap<Object, Object> map = (SealableMap<Object, Object>) result;
        assertTrue("Newly created SealableMap should be empty", map.isEmpty());
    }

    /**
     * Ensure that the {@link SealedSupplier} supplied by the {@link Resolver}
     * is the one stored inside the created {@link SealableMap}.
     *
     * The test uses reflection to read the private field that holds the supplier.
     */
    @Test
    public void testNewInstanceUsesResolverSealedSupplier() throws Exception {
        SealableMapFactory factory = new SealableMapFactory();
        SealedSupplier supplier = new AlwaysUnsealedSupplier();
        Resolver resolver = new TestResolver(supplier);

        SealableMap<?, ?> map = (SealableMap<?, ?>) factory.newInstance(Object.class, new JsonObject(), resolver);

        // The internal field name used by SealableMap to keep the supplier is "sealedSupplier".
        // If the implementation changes, this test will fail, which is acceptable because it
        // signals a contract breach.
        Field supplierField = SealableMap.class.getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object actualSupplier = supplierField.get(map);

        assertSame("The SealedSupplier inside the map must be the one provided by the resolver",
                supplier, actualSupplier);
    }

    /**
     * Verify that each call to {@code newInstance} yields a distinct {@link SealableMap}
     * instance (i.e., the factory does not cache or reuse maps).
     */
    @Test
    public void testNewInstanceCreatesDistinctMaps() {
        SealableMapFactory factory = new SealableMapFactory();
        Resolver resolver = new TestResolver(new AlwaysUnsealedSupplier());

        SealableMap<?, ?> first = (SealableMap<?, ?>) factory.newInstance(Object.class, new JsonObject(), resolver);
        SealableMap<?, ?> second = (SealableMap<?, ?>) factory.newInstance(Object.class, new JsonObject(), resolver);

        assertNotSame("Each call to newInstance should produce a new SealableMap", first, second);
    }

    /**
     * The factory must gracefully handle {@code null} arguments for the {@code Class}
     * and {@code JsonObject} parameters. This test simply ensures no {@code NullPointerException}
     * is thrown.
     */
    @Test
    public void testNewInstanceHandlesNullArguments() {
        SealableMapFactory factory = new SealableMapFactory();
        Resolver resolver = new TestResolver(new AlwaysUnsealedSupplier());

        // Both parameters are null – the method should still return a valid SealableMap.
        Object result = factory.newInstance(null, null, resolver);
        assertNotNull("Result should not be null when both class and JsonObject arguments are null", result);
        assertTrue("Result must be a SealableMap", result instanceof SealableMap);
    }
}
