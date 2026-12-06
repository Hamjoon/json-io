package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SealableMapFactoryTest {

    private SealableMapFactory factory;

    @Before
    public void setUp() {
        factory = new SealableMapFactory();
    }

    /**
     * Minimal concrete Resolver implementation required for the tests.
     */
    private static class TestResolver extends Resolver {
        private final SealedSupplier supplier;

        TestResolver(SealedSupplier supplier) {
            // Resolver constructor: (ReadOptions, ReferenceTracker, Converter)
            // All three arguments have public default constructors (or can be null for Converter).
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

    /**
     * Helper that extracts the private {@code sealedSupplier} field from a SealableMap
     * instance via reflection.
     */
    private static SealedSupplier extractSealedSupplier(SealableMap<?, ?> map) throws Exception {
        Field field = SealableMap.class.getDeclaredField("sealedSupplier");
        field.setAccessible(true);
        return (SealedSupplier) field.get(map);
    }

    @Test
    public void testNewInstanceCreatesSealableMapWithSuppliedSupplier() throws Exception {
        // Arrange
        SealedSupplier mockSupplier = Mockito.mock(SealedSupplier.class);
        Resolver resolver = new TestResolver(mockSupplier);
        JsonObject dummyJson = new JsonObject(); // empty JsonObject – content irrelevant

        // Act
        Object result = factory.newInstance(Map.class, dummyJson, resolver);

        // Assert: correct type
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of SealableMap",
                result instanceof SealableMap);

        // Assert: the internal sealed supplier matches the one supplied by the resolver
        SealableMap<?, ?> sealableMap = (SealableMap<?, ?>) result;
        SealedSupplier extracted = extractSealedSupplier(sealableMap);
        assertSame("SealedSupplier inside SealableMap must be the one from resolver",
                mockSupplier, extracted);

        // Assert basic Map behaviour (empty on construction)
        assertTrue("New SealableMap should be empty", sealableMap.isEmpty());
        assertEquals("Size should be zero", 0, sealableMap.size());

        // Put a value and verify retrieval
        sealableMap.put("key", "value");
        assertEquals("Value should be retrievable after put", "value", sealableMap.get("key"));
        assertEquals("Size should be one after put", 1, sealableMap.size());
    }

    @Test
    public void testNewInstanceHandlesNullSealedSupplierGracefully() throws Exception {
        // Arrange: resolver that returns null for the sealed supplier
        Resolver resolver = new TestResolver(null);
        JsonObject dummyJson = new JsonObject();

        // Act
        Object result = factory.newInstance(Map.class, dummyJson, resolver);

        // Assert
        assertNotNull("Factory should still create a SealableMap even when supplier is null",
                result);
        assertTrue(result instanceof SealableMap);
        SealableMap<?, ?> map = (SealableMap<?, ?>) result;

        // The internal supplier field should be null
        SealedSupplier extracted = extractSealedSupplier(map);
        assertNull("Internal sealedSupplier should be null when resolver provides null", extracted);
    }

    @Test
    public void testNewInstanceIgnoresClassAndJsonObjectParameters() throws Exception {
        // Arrange
        SealedSupplier supplier = Mockito.mock(SealedSupplier.class);
        Resolver resolver = new TestResolver(supplier);
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("irrelevant", "data");

        // Act
        Object resultWithMapClass = factory.newInstance(Map.class, jsonObject, resolver);
        Object resultWithObjectClass = factory.newInstance(Object.class, jsonObject, resolver);
        Object resultWithNullClass = factory.newInstance(null, jsonObject, resolver);

        // Assert: all results are non‑null SealableMap instances
        assertThat(resultWithMapClass, instanceOf(SealableMap.class));
        assertThat(resultWithObjectClass, instanceOf(SealableMap.class));
        assertThat(resultWithNullClass, instanceOf(SealableMap.class));
    }
}
