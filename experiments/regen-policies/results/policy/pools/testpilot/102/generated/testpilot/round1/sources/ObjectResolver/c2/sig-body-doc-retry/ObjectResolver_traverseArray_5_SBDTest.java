package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;

import static org.junit.Assert.*;

/**
 * Fixed version of the original test.  The changes are:
 * <ul>
 *   <li>ObjectResolver now requires a {@link ReadOptions}, {@link ReferenceTracker}
 *       and a {@link Converter} in its constructor – we provide mocks for all three.</li>
 *   <li>The overridden methods now match the visibility of the original methods
 *       (they are {@code public} in the library, not {@code protected}).</li>
 *   <li>All necessary imports have been added.</li>
 * </ul>
 */
public class ObjectResolver_traverseArray_5_SBDTest {

    /**
     * A thin wrapper around {@link ObjectResolver} that makes the protected
     * {@code traverseArray} method visible and supplies the minimal collaborators
     * required for the method to run without touching the rest of the library.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;

        TestableObjectResolver() {
            // Create simple Mockito stubs – the test only needs them to exist,
            // not to perform any real work.
            this.readOptions = Mockito.mock(ReadOptions.class);
            this.referenceTracker = Mockito.mock(ReferenceTracker.class);
            this.converter = Mockito.mock(Converter.class);

            // By default a class is considered reference‑able, so return false for the
            // “non‑referenceable” check.
            Mockito.when(readOptions.isNonReferenceableClass(Mockito.any()))
                   .thenReturn(false);

            // Call the superclass constructor with the mocked collaborators.
            super(readOptions, referenceTracker, converter);
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public ReferenceTracker getReferences() {
            return referenceTracker;
        }

        @Override
        public Object readWithFactoryIfExists(Object element, Class<?> type) {
            // No factories are used in this test.
            return null;
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            // For the simple cases exercised in the test we never need to create a new
            // instance – return a generic Object placeholder.
            return new Object();
        }

        @Override
        public void push(JsonObject jsonObj) {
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
        // 1. Prepare a JsonObject that represents an Integer[] with three items:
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
