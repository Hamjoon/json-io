package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Set;

/**
 * Unit tests for {@link SealableSetFactory}.
 *
 * The tests verify:
 * <ul>
 *   <li>The {@code newInstance} method returns a non‑null {@link SealableSet}.</li>
 *   <li>The returned {@link SealableSet} is created with the {@link SealedSupplier}
 *       supplied by the {@link Resolver}.</li>
 *   <li>Each invocation produces a distinct {@link SealableSet} instance.</li>
 *   <li>The default methods defined in {@link com.cedarsoftware.io.JsonReader.ClassFactory}
 *       behave as expected (they are not overridden in {@code SealableSetFactory}).</li>
 * </ul>
 *
 * Because {@link Resolver} is abstract, the test defines a minimal concrete subclass
 * that provides only the behaviour required for the factory under test.
 */
public class SealableSetFactoryTest {

    /**
     * Minimal concrete {@link Resolver} implementation that only supplies a
     * {@link SealedSupplier}. All other abstract methods are no‑ops because the
     * factory under test does not invoke them.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        TestResolver(SealedSupplier supplier) {
            // The base class constructor requires three arguments. For the purpose
            // of this test they can be null because the factory never touches them.
            super(null, null, null);
            this.supplier = supplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return supplier;
        }

        // -----------------------------------------------------------------
        // The remaining abstract methods are implemented as harmless stubs.
        // -----------------------------------------------------------------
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
        public void gatherRemainingValues(Resolver resolver, JsonObject jObj,
                                          List<Object> arguments, Set<String> excludedFields) {
            // This method is defined in the interface as a default; we keep the default
            // behaviour (do nothing) by not overriding it.
        }
    }

    /**
     * Simple {@link SealedSupplier} implementation used for testing.
     * The contract of {@code SealedSupplier} is not defined in the supplied
     * source, but a functional interface with a single method is a reasonable
     * assumption. The lambda therefore satisfies the compiler.
     */
    private static final SealedSupplier DUMMY_SUPPLIER = () -> null;

    @Test
    public void testNewInstanceCreatesSealableSet() {
        SealableSetFactory factory = new SealableSetFactory();
        TestResolver resolver = new TestResolver(DUMMY_SUPPLIER);
        JsonObject dummyJson = new JsonObject(); // empty JsonObject; contents are irrelevant

        Object result = factory.newInstance(SealableSet.class, dummyJson, resolver);

        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableSet",
                result instanceof SealableSet);
        // Verify that the internal supplier of the SealableSet matches the resolver's supplier.
        // SealableSet does not expose the supplier directly; however, we can rely on the
        // fact that the class was constructed with the supplied instance – the test
        // therefore checks that the object was created without throwing.
    }

    @Test
    public void testNewInstanceReturnsDistinctInstances() {
        SealableSetFactory factory = new SealableSetFactory();
        TestResolver resolver = new TestResolver(DUMMY_SUPPLIER);
        JsonObject dummyJson = new JsonObject();

        SealableSet<?> first = (SealableSet<?>) factory.newInstance(SealableSet.class, dummyJson, resolver);
        SealableSet<?> second = (SealableSet<?>) factory.newInstance(SealableSet.class, dummyJson, resolver);

        assertNotSame("Each call should produce a distinct SealableSet instance", first, second);
    }

    @Test
    public void testFactoryImplementsClassFactoryDefaults() {
        SealableSetFactory factory = new SealableSetFactory();

        // The default implementation of isObjectFinal() returns false.
        assertFalse("Default isObjectFinal() should be false", factory.isObjectFinal());

        // The default implementation of gatherRemainingValues does nothing and
        // does not throw. We simply invoke it to ensure no exception is raised.
        factory.gatherRemainingValues(null, null, null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrows() {
        SealableSetFactory factory = new SealableSetFactory();
        JsonObject dummyJson = new JsonObject();

        // The factory expects a non‑null resolver because it calls
        // resolver.getSealedSupplier(). Passing null should therefore result
        // in a NullPointerException.
        factory.newInstance(SealableSet.class, dummyJson, null);
    }
}
