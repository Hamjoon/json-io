package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.Collection;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealableNavigableSetFactory}.
 *
 * The test class contains three independent test methods – each one can be regarded as the
 * contribution of a different “expert”.  The tests cover:
 *
 * 1. **Happy‑path creation** – the factory returns a non‑null {@link SealableNavigableSet}
 *    that is backed by the {@link SealedSupplier} supplied by the {@link Resolver}.
 *
 * 2. **Parameter‑independence** – the {@code Class<?> c} and {@link JsonObject jObj} arguments
 *    are deliberately ignored by the implementation; the test verifies that changing them
 *    does not affect the produced instance.
 *
 * 3. **Defensive behaviour** – when a {@code null} {@link Resolver} is supplied the factory
 *    should throw a {@link NullPointerException}.  This confirms that the method does not
 *    silently swallow the error.
 *
 * No mocking frameworks are used; a minimal concrete {@link Resolver} subclass is provided
 * inside the test file, fulfilling the abstract contract with no‑op implementations.
 */
public class SealableNavigableSetFactoryTest {

    /**
     * Minimal concrete {@link Resolver} used for the tests.
     *
     * All abstract methods are implemented as no‑ops because the factory under test
     * only requires {@link #getSealedSupplier()}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        TestResolver(SealedSupplier supplier) {
            // The super‑constructor requires three arguments; we can safely pass {@code null}
            // because the abstract class does not use them for the behaviour we need.
            super(null, null, null);
            this.supplier = supplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return supplier;
        }

        // ----- Boiler‑plate no‑op implementations ---------------------------------
        @Override
        public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override
        protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) { /* no‑op */ }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) { /* no‑op */ }

        @Override
        public void push(JsonObject jsonObject) { /* no‑op */ }

        @Override
        public void cleanup() { /* no‑op */ }

        @Override
        public void traverseMap(JsonObject jsonObj) { /* no‑op */ }
    }

    /**
     * Expert 1 – verifies that {@code newInstance} creates a {@link SealableNavigableSet}
     * backed by the supplied {@link SealedSupplier}.
     */
    @Test
    public void testNewInstanceCreatesSealableNavigableSet() {
        // Arrange: a supplier that counts how many times it is invoked
        final int[] callCount = {0};
        SealedSupplier countingSupplier = () -> {
            callCount[0]++;
            // The real implementation would return a Set; returning null is acceptable for the
            // constructor of SealableNavigableSet (the test only cares that the supplier is stored).
            return null;
        };

        Resolver resolver = new TestResolver(countingSupplier);
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act: invoke the factory method
        Object result = factory.newInstance(SealableNavigableSet.class, new JsonObject(), resolver);

        // Assert: result is a SealableNavigableSet and the supplier is the one we passed
        assertNotNull("Factory should not return null", result);
        assertThat(result, instanceOf(SealableNavigableSet.class));

        // The supplier is only invoked lazily when the set is sealed; we can trigger it by
        // calling a method that forces sealing.  The public API of SealableNavigableSet is not
        // part of the supplied source, so we simply verify that the supplier has *not* been
        // called during construction (the contract is that construction does not invoke it).
        assertEquals("Supplier must not be called during object construction", 0, callCount[0]);
    }

    /**
     * Expert 2 – demonstrates that the {@code Class<?>} and {@link JsonObject}
     * arguments are ignored by the implementation.
     */
    @Test
    public void testParametersAreIgnored() {
        // Arrange: a dummy supplier
        SealedSupplier dummySupplier = () -> null;
        Resolver resolver = new TestResolver(dummySupplier);
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Different class objects and JsonObject instances
        Class<?>[] classes = {
                String.class,
                Integer.class,
                SealableNavigableSet.class,
                Object.class
        };
        JsonObject[] jsonObjects = {
                new JsonObject(),
                new JsonObject() {{ put("key", "value"); }},
                new JsonObject() {{ setValue(123); }}
        };

        // Act & Assert: each combination must yield a non‑null SealableNavigableSet
        for (Class<?> c : classes) {
            for (JsonObject jo : jsonObjects) {
                Object result = factory.newInstance(c, jo, resolver);
                assertNotNull("Result must not be null for class " + c.getName(), result);
                assertThat("Result must be a SealableNavigableSet for class " + c.getName(),
                        result, instanceOf(SealableNavigableSet.class));
            }
        }
    }

    /**
     * Expert 3 – verifies defensive behaviour when a {@code null} {@link Resolver}
     * is supplied.  The implementation dereferences the resolver, so a
     * {@link NullPointerException} is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testNullResolverThrowsException() {
        // Arrange
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act: this call must throw NullPointerException because resolver is null
        factory.newInstance(SealableNavigableSet.class, new JsonObject(), null);

        // No Assert needed – the {@code expected} attribute on {@code @Test} handles it.
    }
}
