package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SealableListFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic successful creation of a {@link SealableList}.</li>
 *   <li>Behaviour when {@code null} arguments are supplied.</li>
 *   <li>Behaviour when the {@link Resolver} returns a {@code null}
 *       {@link SealedSupplier} (the {@link SealableList} constructor is expected
 *       to reject a {@code null} supplier).</li>
 * </ul>
 *
 * The {@link Resolver} abstract class is instantiated via a minimal concrete
 * subclass that supplies only the behaviour required for the tests.
 */
public class SealableListFactoryTest {

    /**
     * Minimal concrete {@link Resolver} implementation used only for the
     * {@link SealableListFactory#newInstance(Class, JsonObject, Resolver)} tests.
     * All abstract methods are implemented as no‑ops / stubs because they are
     * irrelevant for the behaviour under test.
     */
    private static class DummyResolver extends Resolver {
        private final SealedSupplier supplier;

        DummyResolver(SealedSupplier supplier) {
            // The protected constructor of Resolver requires three arguments.
            // For the purpose of these tests they are not used, so we pass null.
            super(null, null, null);
            this.supplier = supplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return supplier;
        }

        // --------------------------------------------------------------------
        // Stub implementations of abstract methods – they are never called by
        // the code under test.
        // --------------------------------------------------------------------
        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            /* no‑op */
        }

        @Override
        public void push(JsonObject jsonObject) { /* no‑op */ }
    }

    /**
     * Verifies that {@code newInstance} returns a non‑null {@link SealableList}
     * when a valid {@link Resolver} (with a non‑null {@link SealedSupplier}) is
     * supplied.
     */
    @Test
    public void testNewInstanceCreatesSealableList() {
        // Arrange
        SealableListFactory factory = new SealableListFactory();
        SealedSupplier supplier = new SealedSupplier(); // assumed to have a public no‑arg ctor
        Resolver resolver = new DummyResolver(supplier);
        Class<?> dummyClass = Object.class;
        JsonObject dummyJson = new JsonObject();

        // Act
        Object result = factory.newInstance(dummyClass, dummyJson, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableList",
                result instanceof SealableList);
        // The concrete type of the generic argument is irrelevant for this test.
    }

    /**
     * The factory does not use the {@code Class<?>} or {@link JsonObject}
     * parameters, but they must be accepted without causing failures.
     * This test passes {@code null} for both to ensure the method tolerates
     * such inputs (the only required non‑null argument is the {@link Resolver}).
     */
    @Test
    public void testNewInstanceWithNullClassAndJsonObject() {
        // Arrange
        SealableListFactory factory = new SealableListFactory();
        SealedSupplier supplier = new SealedSupplier();
        Resolver resolver = new DummyResolver(supplier);

        // Act
        Object result = factory.newInstance(null, null, resolver);

        // Assert
        assertNotNull("Result should still be a non‑null SealableList even when class and JsonObject are null",
                result);
        assertTrue(result instanceof SealableList);
    }

    /**
     * Passing a {@code null} {@link Resolver} must result in a
     * {@link NullPointerException} because the factory immediately dereferences
     * the resolver to obtain the {@link SealedSupplier}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsException() {
        // Arrange
        SealableListFactory factory = new SealableListFactory();

        // Act – this should throw NPE
        factory.newInstance(Object.class, new JsonObject(), null);
    }

    /**
     * If the {@link Resolver} returns a {@code null} {@link SealedSupplier},
     * the {@link SealableList} constructor is expected to reject it (the
     * actual library throws {@link NullPointerException} in that situation).
     * This test verifies that the exception propagates out of {@code newInstance}.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWhenResolverSuppliesNullSupplierThrowsException() {
        // Arrange
        SealableListFactory factory = new SealableListFactory();
        Resolver resolver = new DummyResolver(null); // supplier is null

        // Act – should result in NPE from SealableList constructor
        factory.newInstance(Object.class, new JsonObject(), resolver);
    }
}
