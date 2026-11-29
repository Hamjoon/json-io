package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.util.Collections;

import static org.junit.Assert.*;

public class ObjectResolver_traverseArray_5_SBDTest {

    /**
     * A thin wrapper around {@link ObjectResolver} that makes the protected
     * {@code traverseArray} method visible and supplies the minimal collaborators
     * required for the method to run without touching the rest of the library.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;

        TestableObjectResolver() {
            // Very small stubs – the test only needs them to exist, not to do anything.
            this.readOptions = Mockito.mock(ReadOptions.class);
            this.referenceTracker = Mockito.mock(ReferenceTracker.class);
            // By default a class is considered reference‑able, so return false for the
            // “non‑referenceable” check.
            Mockito.when(readOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        protected ReferenceTracker getReferences() {
            return referenceTracker;
        }

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> type) {
            // No factories are used in this test.
            return null;
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // For the simple cases exercised in the test we never need to create a new
            // instance – return a generic Object placeholder.
            return new Object();
        }

        @Override
        protected void push(JsonObject jsonObj) {
            // No further processing is required for the test scenario.
        }

        // Expose the protected method for the test.
        public void invokeTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() {
        // ------------------------------------------------------------
        // 1. Prepare a JsonObject that represents an int[] with three items:
        //    [1, null, 3]
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        Integer[] targetArray = (Integer[]) Array.newInstance(Integer.class, 3);
        json.setTarget(targetArray);                     // the array that will be filled
        json.setItems(new Object[]{1, null, 3});         // raw JSON items
        json.setType(Integer[].class);                   // declared component type

        // ------------------------------------------------------------
        // 2. Run the method under test.
        // ------------------------------------------------------------
        TestableObjectResolver resolver = new TestableObjectResolver();
        resolver.invokeTraverseArray(json);

        // ------------------------------------------------------------
        // 3. Verify that the target array now contains the expected values.
        // ------------------------------------------------------------
        assertEquals(Integer.valueOf(1), targetArray[0]);
        assertNull(targetArray[1]);
        assertEquals(Integer.valueOf(3), targetArray[2]);

        // ------------------------------------------------------------
        // 4. The JsonObject should be cleared after processing.
        // ------------------------------------------------------------
        assertTrue(json.isFinished);
        assertEquals(0, json.size());
        assertNull(json.getTarget());
        assertNull(json.getItems());
    }
}
