package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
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
        // expose the protected method
        public void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        // all of the following methods are either not needed for this test
        // or we provide a deterministic stub implementation.

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> compType) {
            return null; // no factory handling for this test
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // For the purpose of this test we never reach this branch,
            // but we return a generic Object to keep the contract.
            return new Object();
        }

        @Override
        protected void push(JsonObject jsonObj) {
            // No recursion needed for the scenarios we test.
        }

        @Override
        protected Map<Long, JsonObject> getReferences() {
            return Collections.emptyMap(); // no references in this test
        }

        @Override
        protected ReadOptions getReadOptions() {
            // Return a mock that reports no class as non‑referenceable.
            ReadOptions ro = Mockito.mock(ReadOptions.class);
            Mockito.when(ro.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);
            return ro;
        }

        @Override
        protected java.util.List<UnresolvedReference> getUnresolvedRefs() {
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
