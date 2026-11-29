package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests for the protected {@code ObjectResolver.traverseArray(JsonObject)} method.
 * The test uses a concrete subclass that exposes the method and mocks the
 * collaborators required by the implementation.
 */
public class ObjectResolver_traverseArray_5_SBTest {

    /**
     * Concrete subclass that makes {@code traverseArray} public and stubs out
     * the protected methods that {@code traverseArray} calls.
     */
    private static class TestResolver extends ObjectResolver {

        /** Construct the resolver with mocked collaborators required by the super‑class. */
        public TestResolver() {
            super(Mockito.mock(ReadOptions.class),
                  Mockito.mock(ReferenceTracker.class),
                  Mockito.mock(Converter.class));
        }

        /** Expose the protected {@code traverseArray} method for testing. */
        public void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        /* -----------------------------------------------------------------
         * Stub implementations – the real logic is not needed for the test.
         * ----------------------------------------------------------------- */

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> compType) {
            // No factory handling for this test – just return the element unchanged.
            return element;
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // This test never reaches this branch, but we must return a non‑null object.
            return new Object();
        }

        @Override
        public void push(JsonObject jsonObj) {
            // No recursion needed for the scenarios we test.
        }

        @Override
        public Map<Long, JsonObject> getReferences() {
            // No references are used in this test.
            return Collections.emptyMap();
        }

        @Override
        public ReadOptions getReadOptions() {
            // Mock that reports no class as non‑referenceable.
            ReadOptions ro = Mockito.mock(ReadOptions.class);
            Mockito.when(ro.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);
            return ro;
        }

        @Override
        public List<UnresolvedReference> getUnresolvedRefs() {
            // Not used in this test – return an empty list.
            return Collections.emptyList();
        }
    }

    @Test
    public void testTraverseArray() {
        // --------------------------------------------------------------------
        // Scenario 1: String[] array – null element and empty string element.
        // --------------------------------------------------------------------
        String[] stringTarget = new String[2];
        JsonObject stringJson = Mockito.mock(JsonObject.class);
        Mockito.when(stringJson.getLength()).thenReturn(2);
        Mockito.when(stringJson.getTarget()).thenReturn(stringTarget);
        Object[] stringItems = new Object[]{null, ""};
        Mockito.when(stringJson.getJsonArray()).thenReturn(stringItems);
        Mockito.doNothing().when(stringJson).clear();

        TestResolver resolver = new TestResolver();
        resolver.callTraverseArray(stringJson);

        assertNull("First element should be null", stringTarget[0]);
        assertEquals("Second element should be the empty string (String[] does not treat it as null)",
                "", stringTarget[1]);

        // --------------------------------------------------------------------
        // Scenario 2: Integer[] array – null element and empty string element.
        // The empty string should be converted to null because the component
        // type is not String.class nor Object.class.
        // --------------------------------------------------------------------
        Integer[] intTarget = new Integer[2];
        JsonObject intJson = Mockito.mock(JsonObject.class);
        Mockito.when(intJson.getLength()).thenReturn(2);
        Mockito.when(intJson.getTarget()).thenReturn(intTarget);
        Object[] intItems = new Object[]{"", Integer.valueOf(42)};
        Mockito.when(intJson.getJsonArray()).thenReturn(intItems);
        Mockito.doNothing().when(intJson).clear();

        resolver.callTraverseArray(intJson);

        assertNull("Empty string should become null for non‑String component type", intTarget[0]);
        assertEquals("Second element should be the integer 42", Integer.valueOf(42), intTarget[1]);
    }
}
