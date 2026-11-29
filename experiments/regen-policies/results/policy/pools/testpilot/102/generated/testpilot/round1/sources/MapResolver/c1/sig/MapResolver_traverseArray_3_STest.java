package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 * The test creates a concrete subclass that exposes the method and overrides {@code resolve}
 * so that we can verify that each element of the supplied JsonObject array is processed.
 */
public class MapResolver_traverseArray_3_STest {

    /**
     * Subclass of {@link MapResolver} that makes {@code traverseArray} public and records
     * each call to {@code resolve}.
     */
    private static class TestableMapResolver extends MapResolver {
        private final List<JsonObject> resolvedElements = new ArrayList<>();

        /** Expose the protected method for testing. */
        public void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        /** Override resolve to capture the elements that would be resolved. */
        @Override
        protected Object resolve(JsonObject jsonObj) {
            resolvedElements.add(jsonObj);
            // Return a dummy value – the actual value is irrelevant for this test.
            return null;
        }

        public List<JsonObject> getResolvedElements() {
            return resolvedElements;
        }
    }

    @Test
    public void testTraverseArray() {
        // Arrange – create a mock JsonObject that pretends to be an array container.
        JsonObject arrayContainer = Mockito.mock(JsonObject.class);
        JsonObject element1 = Mockito.mock(JsonObject.class);
        JsonObject element2 = Mockito.mock(JsonObject.class);

        // The MapResolver implementation expects JsonObject#getArray() to return the list.
        List<JsonObject> mockArray = Arrays.asList(element1, element2);
        Mockito.when(arrayContainer.getArray()).thenReturn(mockArray);

        // Act – invoke the protected method via the testable subclass.
        TestableMapResolver resolver = new TestableMapResolver();
        resolver.callTraverseArray(arrayContainer);

        // Assert – verify that resolve() was called for each array element, in order.
        List<JsonObject> resolved = resolver.getResolvedElements();
        assertEquals("Two elements should have been resolved", 2, resolved.size());
        assertSame("First resolved element should be element1", element1, resolved.get(0));
        assertSame("Second resolved element should be element2", element2, resolved.get(1));

        // Verify that the JsonObject#getArray() method was indeed consulted.
        Mockito.verify(arrayContainer, Mockito.times(1)).getArray();
    }
}
