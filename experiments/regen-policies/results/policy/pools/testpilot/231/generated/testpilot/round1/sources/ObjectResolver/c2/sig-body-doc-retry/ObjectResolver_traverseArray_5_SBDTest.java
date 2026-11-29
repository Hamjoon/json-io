package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.ref.ReferenceTracker;
import com.cedarsoftware.io.convert.Converter;

/**
 * Unit test for {@link ObjectResolver#traverseArray(com.cedarsoftware.io.JsonObject)}.
 * The test verifies that a simple array of boxed primitives is correctly populated
 * from the {@code JsonObject} representation.
 */
public class ObjectResolver_traverseArray_5_SBDTest {

    /**
     * Minimal subclass of {@link ObjectResolver} that exposes the protected
     * {@code traverseArray} method and provides no‑op implementations for the
     * abstract/utility methods that are not exercised by this test.
     */
    private static class TestObjectResolver extends ObjectResolver {

        /** Construct the resolver with dummy collaborators. */
        TestObjectResolver() {
            super(null, null, null); // ReadOptions, ReferenceTracker, Converter
        }

        // No‑op implementations – the test does not need these behaviours.
        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public Object readWithFactoryIfExists(Object element, Class<?> type) {
            return null;
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // nothing to do for this test
        }

        // Expose the protected method for the test.
        public void invokeTraverse(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() {
        // --- arrange ---------------------------------------------------------
        // Target array that will receive the values.
        Integer[] targetArray = new Integer[3];

        // Build a JsonObject that mimics the internal representation of an array.
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(targetArray);                     // the array to fill
        jsonObj.setItems(new Object[]{1, null, 2});         // raw JSON items
        jsonObj.setType(Integer[].class);                  // declared type

        // Ensure the JsonObject is in the initial (unfinished) state.
        assertFalse("JsonObject should start unfinished", jsonObj.isFinished);

        // --- act -------------------------------------------------------------
        new TestObjectResolver().invokeTraverse(jsonObj);

        // --- assert ----------------------------------------------------------
        // The target array must contain the values from the JsonObject.
        assertArrayEquals("Array elements should be transferred correctly",
                new Integer[]{1, null, 2}, targetArray);

        // After processing the array, the JsonObject must be marked finished
        // and its internal items cleared.
        assertTrue("JsonObject should be marked finished", jsonObj.isFinished);
        assertNull("JsonObject items should be cleared", jsonObj.getItems());
    }
}
