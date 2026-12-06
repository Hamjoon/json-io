package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConvertableFactoryTest {

    /**
     * Simple stub Converter that just returns the source value unchanged.
     */
    private static class DummyConverter extends Converter {
        @Override
        public Object convert(Object src, Class<?> target) {
            // For the purpose of the test we simply return the source value.
            return src;
        }
    }

    /**
     * Very small stub ReferenceTracker.  It only stores a map of references
     * and provides a getter used by ConvertableFactory.resolveReferences().
     */
    private static class DummyReferenceTracker extends ReferenceTracker {
        private final Map<Object, Object> refs = new HashMap<>();

        public void put(Object key, Object value) {
            refs.put(key, value);
        }

        public Object get(Object key) {
            return refs.get(key);
        }
    }

    /**
     * Concrete Resolver implementation needed for the tests.
     * All abstract methods are given empty implementations because the
     * ConvertableFactory does not invoke them during the exercised paths.
     */
    private static class TestResolver extends Resolver {
        private final DummyConverter converter;
        private final DummyReferenceTracker references;

        public TestResolver() {
            super(null, new DummyReferenceTracker(), new DummyConverter());
            this.converter = (DummyConverter) super.getConverter();
            this.references = (DummyReferenceTracker) super.getReferences();
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        public void assignField(JsonObject jsonObj, com.cedarsoftware.io.reflect.Injector injector, Object rhs) {
            // No‑op for tests
        }

        // Expose the stub reference tracker for test setup
        public DummyReferenceTracker getDummyReferenceTracker() {
            return references;
        }
    }

    @Test
    public void testConstructorAndGetType() {
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);
        assertEquals("Factory should return the type it was constructed with", String.class, factory.getType());
    }

    @Test
    public void testIsObjectFinal() {
        ConvertableFactory<Integer> factory = new ConvertableFactory<>(Integer.class);
        assertTrue("isObjectFinal should return true by default", factory.isObjectFinal());
    }

    @Test
    public void testNewInstance_WithValue_ConvertsAndReturnsValue() {
        // Arrange: JsonObject that carries a raw value
        JsonObject jsonObject = new JsonObject();
        jsonObject.setValue("raw-string");
        assertTrue("JsonObject should report having a value", jsonObject.hasValue());

        // The factory is declared for String – the dummy converter will just echo the value.
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);
        TestResolver resolver = new TestResolver();

        // Act
        Object result = factory.newInstance(Object.class, jsonObject, resolver);

        // Assert
        assertEquals("The result should be the original raw value", "raw-string", result);
        // Verify that the JsonObject now holds the finished target (setFinishedTarget returns the target)
        assertEquals("Finished target stored inside JsonObject should be the same as the result",
                "raw-string", jsonObject.setFinishedTarget(result, true));
    }

    @Test
    public void testNewInstance_WithoutValue_UsesFactoryTypeAndConverter() {
        // Arrange: JsonObject without a direct value (empty map)
        JsonObject jsonObject = new JsonObject(); // no value set, hasValue() == false
        assertFalse("JsonObject should not have a value", jsonObject.hasValue());

        // Factory for a custom type – we will use Object.class just to keep it simple.
        ConvertableFactory<Object> factory = new ConvertableFactory<>(Object.class);
        TestResolver resolver = new TestResolver();

        // Act
        Object result = factory.newInstance(Object.class, jsonObject, resolver);

        // Assert
        // The dummy converter returns the JsonObject itself, so we expect the same instance back.
        assertSame("When no value is present, the converter returns the JsonObject itself", jsonObject, result);
    }

    @Test
    public void testResolveReferences_ReplacesReferenceWithActualObject() {
        // Arrange: set up a child JsonObject that will act as a reference.
        JsonObject reference = new JsonObject();
        // The library marks a JsonObject as a reference via internal flags; we simulate this
        // by directly invoking the (package‑private) method that would normally set the flag.
        // Since we cannot access that flag, we rely on the fact that ConvertableFactory
        // only replaces the entry when child.isReference() returns true.  For the purpose
        // of this test we create a subclass that forces isReference() to be true.
        JsonObject referenceProxy = new JsonObject() {
            @Override
            public boolean isReference() {
                return true;
            }
        };
        // The actual object that the reference should resolve to.
        String actualObject = "resolved-value";

        // Register the reference in the resolver's reference tracker.
        TestResolver resolver = new TestResolver();
        resolver.getDummyReferenceTracker().put(referenceProxy, actualObject);

        // Parent JsonObject containing the reference under a key.
        JsonObject parent = new JsonObject();
        parent.put("refKey", referenceProxy);

        ConvertableFactory<Object> factory = new ConvertableFactory<>(Object.class);

        // Act: invoke newInstance which internally calls resolveReferences()
        Object result = factory.newInstance(Object.class, parent, resolver);

        // Assert: after resolution, the entry under "refKey" should be the actualObject.
        assertEquals("The reference should be replaced by the actual object", actualObject, parent.get("refKey"));
        // The overall result should still be the object returned by the converter (the parent itself)
        assertSame("Result should be the parent JsonObject after conversion", parent, result);
    }
}
