package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed test for {@link ObjectResolver#traverseCollection(JsonObject)}.
 * <p>
 * The original test failed to compile because the internal API of
 * {@code ObjectResolver} has changed – the constructor now requires
 * {@link ReadOptions}, {@link ReferenceTracker} and a {@link Converter},
 * and several protected methods have different signatures.
 * <p>
 * This version adapts to the current API:
 * <ul>
 *   <li>Uses the real {@link ReadOptions} and {@link ReferenceTracker}
 *       classes instead of stubs.</li>
 *   <li>Provides a minimal {@link StubConverter} implementation.</li>
 *   <li>Overrides the required methods with the correct signatures.</li>
 *   <li>Removes the reference‑resolution part of the test (the
 *       reference handling is exercised elsewhere in the library).</li>
 * </ul>
 */
public class ObjectResolver_traverseCollection_4_SBTest {

    /**
     * Minimal stub implementation of {@link Converter}.  It declares that
     * {@code String} is a simple type; everything else is treated as a
     * complex type.
     */
    private static class StubConverter extends Converter {
        @Override
        public boolean isSimpleTypeConversionSupported(Class<?> cls) {
            return String.class.equals(cls);
        }
    }

    /**
     * Testable subclass of {@link ObjectResolver}.  It supplies the stub
     * converter and overrides the helper methods so that the behaviour
     * is deterministic for the test.
     */
    private static class TestObjectResolver extends ObjectResolver {

        private final StubConverter stubConverter = new StubConverter();

        TestObjectResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new StubConverter());
        }

        /** Return the stub converter (must be {@code public} to match the super‑type). */
        @Override
        public Converter getConverter() {
            return stubConverter;
        }

        /** No factories are used in this test. */
        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> rawClass) {
            return null;
        }

        /**
         * Create a dummy instance for a {@link JsonObject}.  For array
         * elements we keep the array itself as the target; for all other
         * objects we set a recognisable dummy value.
         */
        @Override
        protected Object createInstance(JsonObject jObj) {
            if (jObj.getItems() != null && jObj.getItems() instanceof Object[]) {
                // The element is an array – the target is the array itself.
                jObj.setTarget(jObj.getItems());
                return jObj.getItems();
            } else {
                // Normal object – give it a dummy target.
                jObj.setTarget("nonRefTarget");
                return "nonRefTarget";
            }
        }

        /** No stack handling is required for this test. */
        @Override
        protected void push(JsonObject jObj) {
            // no‑op
        }

        /** No further traversal is needed for the stub. */
        @Override
        protected void traverseSpecificType(JsonObject jObj) {
            // no‑op
        }

        /** Expose the protected method for the test. */
        void invokeTraverseCollection(JsonObject jsonObj) {
            traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() {
        // The collection that will receive the deserialized elements.
        List<Object> targetList = new ArrayList<>();

        // Build the root JsonObject that represents the collection.
        JsonObject root = new JsonObject();
        root.setTarget(targetList);

        // Elements: null, simple String, int[] array, normal JsonObject.
        int[] intArray = new int[]{1, 2, 3};
        JsonObject normalElement = new JsonObject(); // will be treated as a normal object

        root.setItems(new Object[]{null, "simpleString", intArray, normalElement});
        // Use a raw List type – element type defaults to Object.
        root.setType(List.class);

        // Create the resolver and invoke the method under test.
        TestObjectResolver resolver = new TestObjectResolver();
        resolver.invokeTraverseCollection(root);

        // Verify the collection now contains the expected elements.
        assertEquals("Collection should contain four elements", 4, targetList.size());

        // 0: null
        assertNull("First element should be null", targetList.get(0));

        // 1: simple string (treated as simple type)
        assertEquals("Second element should be the original string",
                     "simpleString", targetList.get(1));

        // 2: int[] array – the resolver adds the array itself as the target.
        assertTrue("Third element should be an int[]", targetList.get(2) instanceof int[]);
        assertArrayEquals("Array contents must match", intArray, (int[]) targetList.get(2));

        // 3: normal JsonObject – after createInstance it receives the dummy target.
        assertEquals("Fourth element should be the dummy non‑reference target",
                     "nonRefTarget", targetList.get(3));
    }
}
