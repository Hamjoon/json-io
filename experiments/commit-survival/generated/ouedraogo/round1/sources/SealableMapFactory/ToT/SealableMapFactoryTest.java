package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableMap;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SealableMapFactoryTest {

    /**
     * Minimal concrete implementation of {@link Resolver} that supplies a predictable {@link SealedSupplier}.
     * All abstract traversal methods are implemented as no‑ops because they are not exercised by the
     * {@link SealableMapFactory} tests.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier sealedSupplier;

        TestResolver(SealedSupplier sealedSupplier) {
            // The protected Resolver constructor requires three arguments.  For the purpose of these tests
            // the options, references and converter are irrelevant, so we pass {@code null} for each.
            super(null, null, null);
            this.sealedSupplier = sealedSupplier;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return sealedSupplier;
        }

        // ----- The following abstract methods are not needed for the current tests.
        // They are implemented as trivial no‑ops or with harmless return values.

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

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op
        }
    }

    /**
     * Simple {@link SealedSupplier} implementation that always returns {@code null}.
     * The actual contract of {@code SealedSupplier} is not relevant for the factory test – we only need
     * an instance that can be passed through the resolver and later inspected via reflection.
     */
    private static class NullSealedSupplier implements SealedSupplier {
        @Override
        public Object get() {
            return null;
        }
    }

    @Test
    public void testNewInstanceCreatesSealableMap() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        SealedSupplier supplier = new NullSealedSupplier();
        Resolver resolver = new TestResolver(supplier);
        JsonObject dummyJson = new JsonObject(); // empty JsonObject – content is irrelevant

        // Act
        Object result = factory.newInstance(SealableMap.class, dummyJson, resolver);

        // Assert
        assertNotNull("Factory should never return null", result);
        assertTrue("Result must be an instance of SealableMap",
                result instanceof SealableMap);
    }

    @Test
    public void testNewInstanceUsesResolverSuppliedSealedSupplier() throws Exception {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        NullSealedSupplier expectedSupplier = new NullSealedSupplier();
        Resolver resolver = new TestResolver(expectedSupplier);
        JsonObject dummyJson = new JsonObject();

        // Act
        Object result = factory.newInstance(SealableMap.class, dummyJson, resolver);
        assertTrue("Result must be a SealableMap", result instanceof SealableMap);
        SealableMap<?, ?> map = (SealableMap<?, ?>) result;

        // The SealableMap implementation stores the supplied SealedSupplier in a private field.
        // Because the public API does not expose it, we retrieve it via reflection.
        Field supplierField = null;
        Class<?> cls = map.getClass();
        // Walk the class hierarchy to find a field of type SealedSupplier
        while (cls != null && supplierField == null) {
            for (Field f : cls.getDeclaredFields()) {
                if (SealedSupplier.class.isAssignableFrom(f.getType())) {
                    supplierField = f;
                    break;
                }
            }
            cls = cls.getSuperclass();
        }
        assertNotNull("SealableMap should contain a field of type SealedSupplier", supplierField);
        supplierField.setAccessible(true);
        Object actualSupplier = supplierField.get(map);

        assertSame("The SealedSupplier inside the SealableMap must be the one provided by the Resolver",
                expectedSupplier, actualSupplier);
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        JsonObject dummyJson = new JsonObject();

        // Act – this should throw NullPointerException because the implementation dereferences resolver
        factory.newInstance(SealableMap.class, dummyJson, null);
    }

    @Test
    public void testNewInstanceAcceptsNullClassAndJsonObject() {
        // Arrange
        SealableMapFactory factory = new SealableMapFactory();
        Resolver resolver = new TestResolver(new NullSealedSupplier());

        // Act – both parameters are null; they are not used by the implementation
        Object result = factory.newInstance(null, null, resolver);

        // Assert
        assertNotNull("Factory should still create a SealableMap when class and JsonObject are null",
                result);
        assertTrue("Result must be a SealableMap", result instanceof SealableMap);
    }
}
