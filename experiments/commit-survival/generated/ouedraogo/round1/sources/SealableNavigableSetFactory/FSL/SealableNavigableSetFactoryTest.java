package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;

import static org.junit.Assert.*;

public class SealableNavigableSetFactoryTest {

    /**
     * Minimal concrete Resolver implementation required for the tests.
     * All abstract methods are stubbed because the factory only uses
     * {@link Resolver#getSealedSupplier()}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier sealedSupplier;

        TestResolver(SealedSupplier sealedSupplier) {
            // The super‑constructor is protected; passing nulls is acceptable for the purpose of this test
            super(null, null, null);
            this.sealedSupplier = sealedSupplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return sealedSupplier;
        }

        // -----------------------------------------------------------------
        // Stub implementations – they are never called by the factory.
        // -----------------------------------------------------------------
        @Override
        public com.cedarsoftware.io.ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public com.cedarsoftware.io.ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public com.cedarsoftware.io.Converter getConverter() {
            return null;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) { }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) { }

        @Override
        protected void traverseArray(JsonObject jsonObj) { }

        @Override
        public void assignField(JsonObject jsonObj,
                                 com.cedarsoftware.io.reflect.Injector injector,
                                 Object rhs) { }
    }

    /**
     * Helper to retrieve the private {@code sealedSupplier} field from
     * {@link SealableNavigableSet}. The field name is inferred from the
     * library source (it is the only constructor argument) and accessed
     * via reflection for verification purposes.
     */
    private static SealedSupplier getSealedSupplierFromSet(SealableNavigableSet<?> set) throws Exception {
        Field f = SealableNavigableSet.class.getDeclaredField("sealedSupplier");
        f.setAccessible(true);
        return (SealedSupplier) f.get(set);
    }

    @Test
    public void testNewInstanceReturnsSealableNavigableSet() throws Exception {
        // Arrange – a simple sealed‑supplier that always returns false
        SealedSupplier supplier = () -> false;
        Resolver resolver = new TestResolver(supplier);
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act
        Object result = factory.newInstance(SealableNavigableSet.class,
                                            new JsonObject(),
                                            resolver);

        // Assert – correct type
        assertNotNull("Factory should not return null", result);
        assertTrue("Result must be a SealableNavigableSet",
                   result instanceof SealableNavigableSet);

        // Verify that the internal supplier is the one we supplied
        SealableNavigableSet<?> set = (SealableNavigableSet<?>) result;
        SealedSupplier internal = getSealedSupplierFromSet(set);
        assertSame("Internal sealed supplier must be the same instance passed via Resolver",
                   supplier, internal);
    }

    @Test
    public void testFactoryCreatesDistinctInstancesOnEachCall() {
        // Arrange
        SealedSupplier supplier = () -> true;
        Resolver resolver = new TestResolver(supplier);
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act
        Object first = factory.newInstance(SealableNavigableSet.class,
                                           new JsonObject(),
                                           resolver);
        Object second = factory.newInstance(SealableNavigableSet.class,
                                            new JsonObject(),
                                            resolver);

        // Assert – two different objects (no caching)
        assertNotSame("Each invocation must produce a new instance",
                      first, second);
        assertTrue(first instanceof SealableNavigableSet);
        assertTrue(second instanceof SealableNavigableSet);
    }

    @Test
    public void testNewInstanceIgnoresJsonObjectAndClassParameters() {
        // Arrange – create a resolver with a supplier that returns true
        SealedSupplier supplier = () -> true;
        Resolver resolver = new TestResolver(supplier);
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act – pass null for JsonObject and a completely unrelated class
        Object result = factory.newInstance(String.class, null, resolver);

        // Assert – still creates a SealableNavigableSet, proving the method
        // does not depend on the supplied class or JsonObject.
        assertTrue(result instanceof SealableNavigableSet);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceThrowsWhenResolverIsNull() {
        // Arrange
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act – resolver is null; the implementation will dereference it
        factory.newInstance(SealableNavigableSet.class,
                            new JsonObject(),
                            null);
        // Expect NPE
    }

    @Test
    public void testSealedSupplierBehaviourIsPreserved() {
        // Arrange – supplier that toggles a flag when queried
        final boolean[] called = {false};
        SealedSupplier supplier = () -> {
            called[0] = true;
            return true;
        };
        Resolver resolver = new TestResolver(supplier);
        SealableNavigableSetFactory factory = new SealableNavigableSetFactory();

        // Act – create the set and then invoke the supplier via reflection
        SealableNavigableSet<?> set = (SealableNavigableSet<?>) factory.newInstance(
                SealableNavigableSet.class,
                new JsonObject(),
                resolver);

        // The supplier is only accessed when the set asks for it.
        // We simulate that call through the private field.
        SealedSupplier internal = null;
        try {
            internal = getSealedSupplierFromSet(set);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        assertNotNull("Internal supplier must not be null", internal);
        // Trigger the supplier
        internal.get();

        // Assert – the supplier was indeed called
        assertTrue("Supplier should have been invoked", called[0]);
    }
}
