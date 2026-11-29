package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseArray_5_SBTest {

    /**
     * A thin concrete subclass of {@link ObjectResolver} that exposes the protected
     * {@code traverseArray} method for testing and supplies minimal stub implementations
     * for the abstract/protected collaborators used by the method.
     */
    private static class TestResolver extends ObjectResolver {
        // Provide a no‑arg constructor that simply forwards to the super‑class.
        TestResolver() {
            super();
        }

        // Stubbed collaborators – the real logic of {@code traverseArray} does not
        // depend on their behaviour for this simple test case.
        @Override
        protected ReadOptions getReadOptions() {
            return mock(ReadOptions.class);
        }

        @Override
        protected ReferenceTracker getReferences() {
            return mock(ReferenceTracker.class);
        }

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> rawComponentType) {
            // No factories are used in this test.
            return null;
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // Not exercised for the simple primitive array case.
            return null;
        }

        @Override
        protected void push(JsonObject jsonObj) {
            // No further processing required for this test.
        }

        // Expose the protected method as public for the test.
        public void invokeTraverseArray(JsonObject jsonObj) {
            traverseArray(jsonObj);
        }
    }

    @Test
    public void testTraverseArray() {
        // --- Arrange ---------------------------------------------------------
        // Target array that will be populated by traverseArray.
        Integer[] targetArray = new Integer[3];

        // Mock JsonObject to supply the required state.
        JsonObject json = mock(JsonObject.class);
        when(json.isFinished()).thenReturn(false);
        when(json.size()).thenReturn(3);
        when(json.getTarget()).thenReturn(targetArray);
        when(json.getItems()).thenReturn(new Object[]{1, 2, null});
        when(json.getType()).thenReturn(Integer[].class);

        // The methods that are called for side‑effects can be left as no‑ops.
        doNothing().when(json).setFinished();
        doNothing().when(json).clear();

        // --- Act -------------------------------------------------------------
        TestResolver resolver = new TestResolver();
        resolver.invokeTraverseArray(json);

        // --- Assert ----------------------------------------------------------
        // Verify that the array was populated correctly.
        assertArrayEquals(new Integer[]{1, 2, null}, targetArray);

        // Verify that the JsonObject was marked as finished and then cleared.
        verify(json, times(1)).setFinished();
        verify(json, times(1)).clear();
    }
}
