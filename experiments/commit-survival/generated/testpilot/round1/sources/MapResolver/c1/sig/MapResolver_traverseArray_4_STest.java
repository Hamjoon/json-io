package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 */
public class MapResolver_traverseArray_4_STest {

    /**
     * A concrete subclass of {@link MapResolver} that exposes the protected {@code traverseArray}
     * method and overrides {@code resolve} so we can count how many times it is invoked.
     */
    private static class TestMapResolver extends MapResolver {
        int resolveInvocationCount = 0;

        /** Expose the protected method for testing. */
        void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        /** Override resolve to simply count invocations. */
        @Override
        protected void resolve(JsonObject jsonObj) {
            resolveInvocationCount++;
        }
    }

    @Test
    public void testTraverseArray() {
        // Create a mock JsonObject that pretends to be an array with two elements.
        JsonObject mockArray = Mockito.mock(JsonObject.class);

        // Two mock elements that would be visited by traverseArray.
        JsonObject element0 = Mockito.mock(JsonObject.class);
        JsonObject element1 = Mockito.mock(JsonObject.class);

        // Simulate the internal map representation of a JsonObject (key -> value).
        // In JSON‑IO an array is represented as a JsonObject whose keys are "0", "1", …
        Map<String, Object> fakeEntrySet = new LinkedHashMap<>();
        fakeEntrySet.put("0", element0);
        fakeEntrySet.put("1", element1);

        // Stub the entrySet() call that traverseArray iterates over.
        Mockito.when(mockArray.entrySet()).thenReturn(fakeEntrySet.entrySet());

        // Use the test subclass to invoke the protected method.
        TestMapResolver resolver = new TestMapResolver();
        resolver.callTraverseArray(mockArray);

        // Verify that resolve was called exactly once for each array element.
        assertEquals("resolve should be invoked for each array element", 2, resolver.resolveInvocationCount);
    }
}
