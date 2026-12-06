package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import static org.junit.Assert.*;

public class SealableSetFactoryTest {

    /**
     * Minimal concrete Resolver implementation required for the tests.
     * All abstract methods are stubbed out because the SealableSetFactory
     * only uses {@link Resolver#getSealedSupplier()}.
     */
    private static class DummyResolver extends Resolver {
        private final SealedSupplier sealedSupplier;

        DummyResolver(SealedSupplier sealedSupplier) {
            // The super‑constructor is protected; we can pass nulls because the
            // tests never use the protected fields.
            super(null, null, null);
            this.sealedSupplier = sealedSupplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return sealedSupplier;
        }

        // -----------------------------------------------------------------
        // The remaining abstract methods are not used by SealableSetFactory.
        // They are implemented as no‑ops or with harmless default returns.
        // -----------------------------------------------------------------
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
    }

    /**
     * Dummy {@link SealedSupplier} implementation.  The real interface/class
     * is not required for the behaviour we are testing – we only need an
     * instance to be passed through the resolver.
     */
    private static class DummySealedSupplier implements SealedSupplier {
        // No behaviour needed for the current tests.
    }

    /**
     * Verify that {@code SealableSetFactory.newInstance(...)} returns a
     * {@link SealableSet} instance that is constructed with the supplier
     * supplied by the resolver.
     */
    @Test
    public void testNewInstanceReturnsSealableSet() {
        // Arrange
        DummySealedSupplier supplier = new DummySealedSupplier();
        Resolver resolver = new DummyResolver(supplier);
        SealableSetFactory factory = new SealableSetFactory();

        // Act
        Object result = factory.newInstance(SealableSet.class, new JsonObject(), resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableSet",
                result instanceof SealableSet);

        // The SealableSet constructor stores the supplier; we can at least
        // confirm that the set is initially empty (a reasonable default).
        SealableSet<?> set = (SealableSet<?>) result;
        assertTrue("Newly created SealableSet should be empty", set.isEmpty());
    }

    /**
     * The factory does not guard against a {@code null} resolver.  Passing
     * {@code null} should therefore raise a {@link NullPointerException}
     * when the method attempts to call {@code resolver.getSealedSupplier()}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        // Arrange
        SealableSetFactory factory = new SealableSetFactory();

        // Act
        factory.newInstance(SealableSet.class, new JsonObject(), null);

        // Assert is handled by the {@code expected} attribute.
    }

    /**
     * Edge case: the supplied {@link Class} argument is ignored by the
     * implementation, but we verify that passing a different class does
     * not affect the returned object type.
     */
    @Test
    public void testNewInstanceIgnoresClassParameter() {
        // Arrange
        DummySealedSupplier supplier = new DummySealedSupplier();
        Resolver resolver = new DummyResolver(supplier);
        SealableSetFactory factory = new SealableSetFactory();

        // Using an unrelated class (String) as the first argument.
        Class<?> unrelatedClass = String.class;

        // Act
        Object result = factory.newInstance(unrelatedClass, new JsonObject(), resolver);

        // Assert
        assertTrue("Result must still be a SealableSet regardless of the class argument",
                result instanceof SealableSet);
    }

    /**
     * Edge case: the {@link JsonObject} argument is also ignored.  Supplying
     * a pre‑populated JsonObject should not influence the created set.
     */
    @Test
    public void testNewInstanceIgnoresJsonObjectParameter() {
        // Arrange
        DummySealedSupplier supplier = new DummySealedSupplier();
        Resolver resolver = new DummyResolver(supplier);
        SealableSetFactory factory = new SealableSetFactory();

        JsonObject jsonObject = new JsonObject();
        jsonObject.put("key", "value"); // populate with dummy data

        // Act
        Object result = factory.newInstance(SealableSet.class, jsonObject, resolver);

        // Assert
        assertTrue("Result must be a SealableSet even when JsonObject contains data",
                result instanceof SealableSet);
    }
}
