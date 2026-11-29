package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a concrete subclass that exposes the method and overrides the
 * protected helper methods so that we can verify the internal behaviour without
 * needing the full serialization infrastructure.
 */
public class ObjectResolver_traverseArray_5_SBTest {

    /**
     * A thin concrete subclass of {@link ObjectResolver} that makes {@code traverseArray}
     * public and records calls to {@code setArrayElement}. All other helper methods are
     * stubbed out with simple behaviour sufficient for the test scenario.
     */
    private static class TestResolver extends ObjectResolver {
        // Records the last call to setArrayElement
        Object lastArray;
        int lastIndex;
        Object lastValue;

        @Override
        public void push(JsonObject json) {
            // No-op for this test
        }

        @Override
        protected ReadOptions getReadOptions() {
            // Return a mock that reports no class as non‑referenceable
            ReadOptions mock = Mockito.mock(ReadOptions.class);
            Mockito.when(mock.isNonReferenceableClass(Mockito.any())).thenReturn(false);
            return mock;
        }

        @Override
        protected ReferenceTracker getReferences() {
            // Return a mock – not used in this test
            return Mockito.mock(ReferenceTracker.class);
        }

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> rawComponentType) {
            // No factories are used in this test
            return null;
        }

        @Override
        protected Object createInstance(JsonObject json) {
            // For the simple test we never need to create a nested instance
            return new Object();
        }

        @Override
        protected void setArrayElement(Object array, int i, Object value) {
            // Record the call and actually set the value on the array
            this.lastArray = array;
            this.lastIndex = i;
            this.lastValue = value;
            java.lang.reflect.Array.set(array, i, value);
        }

        // Expose the protected method for the test
        public void invokeTraverseArray(JsonObject json) {
            super.traverseArray(json);
        }
    }

    @Test
    public void testTraverseArray() {
        // Prepare a simple String[] target array
        String[] target = new String[2];
        Object[] items = new Object[] { "hello", "" };

        // Build the JsonObject that represents the array to be traversed
        JsonObject json = new JsonObject();
        json.setTarget(target);
        json.setItems(items);
        json.setType(String[].class);   // full type of the array

        // Create the resolver and invoke the method under test
        TestResolver resolver = new TestResolver();
        resolver.invokeTraverseArray(json);

        // Verify that the JsonObject is now marked as finished and cleared
        assertTrue("JsonObject should be marked finished", json.isFinished);
        assertEquals("Items should be cleared after traversal", 0, json.size());

        // Verify that the underlying array received the expected values
        assertEquals("First element should be 'hello'", "hello", target[0]);
        assertEquals("Second element should be empty string", "", target[1]);

        // Additionally, ensure that setArrayElement was called for each index
        // (the last call recorded will be for index 1)
        assertSame("Last array recorded should be the target array", target, resolver.lastArray);
        assertEquals("Last index recorded should be 1", 1, resolver.lastIndex);
        assertEquals("Last value recorded should be empty string", "", resolver.lastValue);
    }
}
