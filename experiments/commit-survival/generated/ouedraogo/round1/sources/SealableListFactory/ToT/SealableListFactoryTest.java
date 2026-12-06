package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SealableListFactoryTest {

    private SealableListFactory factory;
    private SealedSupplier mockSupplier;
    private TestResolver resolver;

    @Before
    public void setUp() {
        factory = new SealableListFactory();
        mockSupplier = Mockito.mock(SealedSupplier.class);
        resolver = new TestResolver(mockSupplier);
    }

    /**
     * Verify that {@link SealableListFactory#newInstance(Class, JsonObject, Resolver)}
     * creates a {@link SealableList} that internally holds the {@link SealedSupplier}
     * supplied by the {@link Resolver}.
     */
    @Test
    public void testNewInstanceCreatesSealableListWithResolverSupplier() throws Exception {
        JsonObject dummyJson = new JsonObject(); // not used by the factory, but required by signature

        Object result = factory.newInstance(SealableList.class, dummyJson, resolver);
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a SealableList", result instanceof SealableList);

        // Use reflection to verify that the SealableList was constructed with the mock supplier
        Field supplierField = result.getClass().getDeclaredField("sealedSupplier");
        supplierField.setAccessible(true);
        Object actualSupplier = supplierField.get(result);
        assertSame("SealableList should contain the resolver's sealed supplier", mockSupplier, actualSupplier);
    }

    /**
     * Verify that passing a {@code null} resolver results in a {@link NullPointerException}.
     * The factory does not guard against a null resolver because the contract of
     * {@code JsonReader.ClassFactory} expects a valid resolver.
     */
    @Test(expected = NullPointerException.class)
    public void testNewInstanceWithNullResolverThrowsNPE() {
        JsonObject dummyJson = new JsonObject();
        factory.newInstance(SealableList.class, dummyJson, null);
    }

    /**
     * Minimal concrete implementation of {@link Resolver} required for the tests.
     * All abstract methods are stubbed because the factory only uses {@link Resolver#getSealedSupplier()}.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        TestResolver(SealedSupplier supplier) {
            super(new ReadOptions(), new ReferenceTracker(), null);
            this.supplier = supplier;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for test
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No‑op for test
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return supplier;
        }
    }
}
