package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 */
public class ObjectResolver_traverseArray_5_SBTest {

    /**
     * Simple concrete subclass that exposes {@code traverseArray} as a public method and
     * provides minimal stub implementations for the abstract/protected collaborators.
     */
    private static class TestResolver extends ObjectResolver {
        // expose the protected method for testing
        public void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        // stub: no factories are used
        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> rawComponentType) {
            return null;
        }

        // stub: we never need to create nested instances for this test
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            return null;
        }

        // stub: push is a no‑op for this test
        @Override
        protected void push(JsonObject jsonObj) {
            // no‑op
        }

        // stub: simply set the array element via reflection
        @Override
        protected void setArrayElement(Object array, int index, Object value) {
            java.lang.reflect.Array.set(array, index, value);
        }

        // provide a mock ReadOptions where isNonReferenceableClass returns false for all classes
        @Override
        protected ReadOptions getReadOptions() {
            ReadOptions mock = Mockito.mock(ReadOptions.class);
            Mockito.when(mock.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);
            return mock;
        }

        // provide a mock ReferenceTracker (not used in this test)
        @Override
        protected ReferenceTracker getReferences() {
            return Mockito.mock(ReferenceTracker.class);
        }
    }

    @Test
    public void testTraverseArray() {
        // --- arrange ---------------------------------------------------------
        // target array that will be populated by traverseArray
        Integer[] target = new Integer[3];

        // JsonObject representing the JSON array: [1, null, 3]
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(new Object[]{1, null, 3});
        json.setType(Integer[].class); // the declared type of the array

        TestResolver resolver = new TestResolver();

        // --- act -------------------------------------------------------------
        resolver.callTraverseArray(json);

        // --- assert ----------------------------------------------------------
        // Verify that the target array has been populated correctly
        assertThat("First element should be 1", target[0], is(1));
        assertThat("Second element should be null", target[1], nullValue());
        assertThat("Third element should be 3", target[2], is(3));

        // The JsonObject should be marked finished and cleared
        assertTrue("JsonObject should be marked finished", json.isFinished);
        assertThat("Items should be cleared after processing", json.getItems(), nullValue());
        assertThat("Target should still be the original array reference", json.getTarget(), sameInstance(target));
    }
}
