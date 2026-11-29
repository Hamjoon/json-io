package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;
import java.lang.reflect.ParameterizedType;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for the protected {@code ObjectResolver.traverseCollection(JsonObject)} method.
 */
public class ObjectResolver_traverseCollection_4_SBTest {

    /**
     * A minimal stub implementation of {@link Converter} used by the resolver.
     */
    private static class StubConverter extends Converter {
        @Override
        public boolean isSimpleTypeConversionSupported(Class<?> cls) {
            // Treat String as a simple type, everything else as complex.
            return String.class.equals(cls);
        }
    }

    /**
     * Stub for the reference holder used by {@link ObjectResolver#getReferences()}.
     */
    private static class StubReferences {
        private final Map<Long, JsonObject> map = new ConcurrentHashMap<>();

        void add(Long id, JsonObject obj) {
            map.put(id, obj);
        }

        JsonObject getOrThrow(Long id) {
            JsonObject obj = map.get(id);
            if (obj == null) {
                throw new IllegalStateException("Reference not found: " + id);
            }
            return obj;
        }
    }

    /**
     * Stub for {@link ReadOptions} used by the resolver.
     */
    private static class StubReadOptions extends ReadOptions {
        @Override
        public boolean isNonReferenceableClass(Class<?> cls) {
            // For the purpose of this test, treat no class as non‑referenceable.
            return false;
        }
    }

    /**
     * Testable subclass of {@link ObjectResolver} that overrides the protected
     * helper methods with deterministic stubs.
     */
    private static class TestObjectResolver extends ObjectResolver {
        private final StubConverter stubConverter = new StubConverter();
        private final StubReferences stubReferences = new StubReferences();
        private final StubReadOptions stubReadOptions = new StubReadOptions();

        TestObjectResolver() {
            // Ensure the resolver has a non‑null read options instance.
            setReadOptions(stubReadOptions);
        }

        @Override
        protected Converter getConverter() {
            return stubConverter;
        }

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> rawClass) {
            // No custom factories for this test.
            return null;
        }

        @Override
        protected void createInstance(JsonObject jObj) {
            // For array handling we want the target to be the array itself.
            // For normal JsonObject elements we set a dummy target.
            if (jObj.getItems() != null && jObj.getItems() instanceof Object[]) {
                // array case – target is the array.
                jObj.setTarget(jObj.getItems());
            } else {
                // non‑array case – give a recognizable dummy object.
                jObj.setTarget("nonRefTarget");
            }
        }

        @Override
        protected void push(JsonObject jObj) {
            // No stack needed for this test.
        }

        @Override
        protected StubReferences getReferences() {
            return stubReferences;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return stubReadOptions;
        }

        @Override
        protected void traverseSpecificType(JsonObject jObj) {
            // No further traversal needed for this test.
        }

        // Expose the protected method for testing.
        void invokeTraverseCollection(JsonObject jsonObj) {
            traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() {
        // Prepare the collection that will receive the deserialized elements.
        List<Object> targetList = new ArrayList<>();

        // Build the root JsonObject that represents the collection.
        JsonObject root = new JsonObject();
        root.setTarget(targetList);
        // Items: null, simple String, int[] array, reference JsonObject, normal JsonObject.
        int[] intArray = new int[]{1, 2, 3};
        JsonObject refElement = new JsonObject();
        refElement.setReferenceId(42L); // reference id
        JsonObject normalElement = new JsonObject(); // will be treated as a JsonObject element

        root.setItems(new Object[]{null, "simpleString", intArray, refElement, normalElement});
        // Use a raw List type (no generic info) – element type defaults to Object.
        root.setType(List.class);

        // Prepare the referenced object that the reference id points to.
        JsonObject referenced = new JsonObject();
        referenced.setTarget("referencedTarget");
        // Register the reference in the stubbed reference holder.
        TestObjectResolver resolver = new TestObjectResolver();
        resolver.getReferences().add(42L, referenced);

        // Invoke the method under test.
        resolver.invokeTraverseCollection(root);

        // Verify the collection now contains the expected elements.
        assertEquals("Collection should contain five elements", 5, targetList.size());

        // 0: null
        assertNull("First element should be null", targetList.get(0));

        // 1: simple string (treated as simple type)
        assertEquals("Second element should be the original string", "simpleString", targetList.get(1));

        // 2: int[] array – the resolver adds the array itself as the target.
        assertTrue("Third element should be an int[]", targetList.get(2) instanceof int[]);
        assertArrayEquals("Array contents must match", intArray, (int[]) targetList.get(2));

        // 3: reference – should resolve to the referenced target.
        assertEquals("Fourth element should be the referenced target", "referencedTarget", targetList.get(3));

        // 4: normal JsonObject – after createInstance it receives the dummy target.
        assertEquals("Fifth element should be the dummy non‑reference target", "nonRefTarget", targetList.get(4));
    }
}
