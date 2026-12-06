package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 * The test uses a concrete subclass that exposes the method publicly and stubs out all
 * collaborators so that the logic exercised is limited to the array‑traversal itself.
 */
public class ObjectResolver_traverseArray_5_SBDTest {

    /**
     * Simple test that an {@code Integer[]} array is correctly populated from a
     * {@link JsonObject} containing primitive values, {@code null}s and that the
     * {@code JsonObject} is marked finished after traversal.
     */
    @Test
    public void testTraverseArray() {
        // --- arrange ---------------------------------------------------------
        // target array that will receive the values
        Integer[] target = new Integer[3];

        // JsonObject that mimics the internal representation used by ObjectResolver
        JsonObject json = new JsonObject();
        json.setTarget(target);                     // the array to fill
        json.setItems(new Object[]{1, 2, null});    // raw JSON items
        json.setType(Integer[].class);              // declared type of the array

        // Resolver with all external interactions stubbed out
        TestResolver resolver = new TestResolver();

        // --- act -------------------------------------------------------------
        resolver.publicTraverseArray(json);

        // --- assert ----------------------------------------------------------
        // The target array must contain the same values (including the null)
        assertArrayEquals(new Integer[]{1, 2, null}, target);

        // JsonObject must be marked as finished and its items cleared
        assertTrue("JsonObject should be marked finished", json.isFinished());
        assertNull("JsonObject items should be cleared after traversal", json.getItems());
    }

    /**
     * Concrete subclass of {@link ObjectResolver} that:
     * <ul>
     *   <li>exposes {@code traverseArray} as a public method</li>
     *   <li>overrides all protected/public helper methods used by {@code traverseArray}
     *       with simple stubs so the test can focus on the core array handling.</li>
     * </ul>
     */
    private static class TestResolver extends ObjectResolver {

        /** expose the protected method for testing */
        public void publicTraverseArray(JsonObject json) {
            super.traverseArray(json);
        }

        /** constructor matching the superclass requirements */
        public TestResolver() {
            super(
                Mockito.mock(ReadOptions.class),
                Mockito.mock(ReferenceTracker.class),
                Mockito.mock(Converter.class)
            );
        }

        @Override
        public ReadOptions getReadOptions() {
            // readOptions.isNonReferenceableClass(..) is consulted; return false for all classes.
            ReadOptions ro = Mockito.mock(ReadOptions.class);
            Mockito.when(ro.isNonReferenceableClass(Mockito.any())).thenReturn(false);
            return ro;
        }

        @Override
        public ReferenceTracker getReferences() {
            // No references are used in this test.
            return Mockito.mock(ReferenceTracker.class);
        }

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> type) {
            // No factories are registered for the simple test data.
            return null;
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // Not exercised for primitive wrapper values.
            return null;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // No further processing required for this test.
        }

        @Override
        public void setArrayElement(Object array, int index, Object value) {
            // Directly set the element using reflection (mirrors the real implementation).
            java.lang.reflect.Array.set(array, index, value);
        }
    }
}
