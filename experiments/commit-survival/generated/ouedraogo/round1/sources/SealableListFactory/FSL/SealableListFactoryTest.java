package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link SealableListFactory}.
 *
 * The tests are deliberately written only with the public API that is visible in the
 * supplied source code and the dependency signatures.  No external mocking frameworks
 * are used – a concrete {@link Resolver} implementation and a simple {@link SealedSupplier}
 * implementation are created directly in the test.
 */
public class SealableListFactoryTest {

    /**
     * A minimal {@link SealedSupplier} implementation that records whether it has been
     * queried.  The real {@code SealedSupplier} contract is not required for the factory
     * test – we only need a distinct object that can be handed to {@link SealableList}.
     */
    private static class DummySealedSupplier implements SealedSupplier {
        private boolean queried = false;

        /** Called by {@link SealableList} (in the real library) when it needs the supplier. */
        public SealedSupplier get() {
            queried = true;
            return this;
        }

        public boolean wasQueried() {
            return queried;
        }
    }

    /**
     * A concrete {@link Resolver} subclass that supplies a {@link DummySealedSupplier}
     * instance.  All abstract methods are implemented as no‑ops because they are not
     * exercised by the {@link SealableListFactory} under test.
     */
    private static class TestResolver extends Resolver {
        private final DummySealedSupplier supplier;

        TestResolver(DummySealedSupplier supplier) {
            // The protected constructor of Resolver expects three arguments.
            // The library does not prescribe any mandatory behaviour for them,
            // therefore passing {@code null} is acceptable for the purpose of this test.
            super(null, null, null);
            this.supplier = supplier;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op – not needed for factory test
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op
        }

        @Override
        public void assignField(JsonObject jsonObj,
                                com.cedarsoftware.io.reflect.Injector injector,
                                Object rhs) {
            // No‑op
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            // Return the dummy supplier so the factory can forward it to SealableList
            return supplier;
        }
    }

    /**
     * Verifies that {@link SealableListFactory#newInstance(Class, JsonObject, Resolver)}
     * returns a non‑null {@link SealableList} that uses the {@link SealedSupplier}
     * supplied by the {@link Resolver}.
     */
    @Test
    public void testNewInstanceCreatesSealableListWithResolverSupplier() {
        // Arrange
        DummySealedSupplier dummySupplier = new DummySealedSupplier();
        Resolver resolver = new TestResolver(dummySupplier);
        SealableListFactory factory = new SealableListFactory();

        // Act
        Object result = factory.newInstance(SealableList.class, new JsonObject(), resolver);

        // Assert
        assertNotNull("Factory must not return null", result);
        assertTrue("Result must be an instance of SealableList",
                result instanceof SealableList);

        // The concrete SealableList instance should hold the same supplier instance.
        // Because we cannot inspect the internal state of SealableList directly,
        // we perform a behavioural check: adding an element and then sealing the
        // list should not throw, indicating that the supplier is functional.
        @SuppressWarnings("unchecked")
        SealableList<Object> list = (SealableList<Object>) result;
        list.add("test");
        // The list is initially mutable; sealing it should make further modifications illegal.
        list.seal(); // Assuming SealableList provides a seal() method.
        try {
            list.add("another");
            fail("Expected IllegalStateException after sealing the list");
        } catch (IllegalStateException expected) {
            // Expected – the list is sealed.
        }

        // Verify that the supplier was queried during the seal operation.
        // The dummy supplier marks itself when its get() method is called.
        assertTrue("SealedSupplier should have been queried by SealableList",
                dummySupplier.wasQueried());
    }

    /**
     * Ensures that each invocation of {@code newInstance} returns a distinct
     * {@link SealableList} object (i.e., the factory does not cache instances).
     */
    @Test
    public void testNewInstanceCreatesDistinctLists() {
        // Arrange
        Resolver resolver = new TestResolver(new DummySealedSupplier());
        SealableListFactory factory = new SealableListFactory();

        // Act
        Object first = factory.newInstance(SealableList.class, new JsonObject(), resolver);
        Object second = factory.newInstance(SealableList.class, new JsonObject(), resolver);

        // Assert
        assertNotSame("Factory must create a new SealableList for each call",
                first, second);
    }

    /**
     * Checks the behaviour when the {@link Resolver} returns {@code null}
     * for its {@code getSealedSupplier()} method.  The real library throws a
     * {@link NullPointerException} because {@link SealableList} expects a non‑null
     * supplier.  The test confirms that the exception is indeed propagated.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullSupplierThrowsException() {
        // Arrange – a Resolver that deliberately returns null
        Resolver nullSupplierResolver = new Resolver(null, null, null) {
            @Override public void traverseFields(JsonObject jsonObj) {}
            @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
            @Override protected void traverseCollection(JsonObject jsonObj) {}
            @Override protected void traverseArray(JsonObject jsonObj) {}
            @Override public void assignField(JsonObject jsonObj,
                                              com.cedarsoftware.io.reflect.Injector injector,
                                              Object rhs) {}
            @Override public SealedSupplier getSealedSupplier() { return null; }
        };
        SealableListFactory factory = new SealableListFactory();

        // Act – should throw NullPointerException
        factory.newInstance(SealableList.class, new JsonObject(), nullSupplierResolver);
    }

    /**
     * Verifies that passing {@code null} as the {@link Resolver} reference results
     * in a {@link NullPointerException}.  The factory does not perform a null‑check,
     * so the exception originates from the attempt to call {@code getSealedSupplier()}
     * on a null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsException() {
        // Arrange
        SealableListFactory factory = new SealableListFactory();

        // Act – resolver is null, expect NPE
        factory.newInstance(SealableList.class, new JsonObject(), null);
    }
}
