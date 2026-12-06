package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 */
public class MapResolver_traverseArray_4_STest {

    /**
     * Subclass that exposes the protected {@code traverseArray} method and records calls to {@code resolve}.
     */
    private static class TestMapResolver extends MapResolver {
        final List<JsonObject> resolved = new ArrayList<>();

        /** Constructor that supplies the required collaborators (mocked). */
        TestMapResolver() {
            super(Mockito.mock(ReadOptions.class),
                  Mockito.mock(ReferenceTracker.class),
                  Mockito.mock(Converter.class));
        }

        /** Expose the protected method for testing. */
        void callTraverseArray(JsonObject obj) {
            super.traverseArray(obj);
        }

        /** Override resolve to capture the JsonObject instances that are processed. */
        @Override
        protected Object resolve(JsonObject json) {
            resolved.add(json);
            return null; // the actual return value is irrelevant for this test
        }
    }

    @Test
    public void testTraverseArray() {
        // Mock a JsonObject that represents an array with two elements
        JsonObject arrayObj = Mockito.mock(JsonObject.class);
        JsonObject element1 = Mockito.mock(JsonObject.class);
        JsonObject element2 = Mockito.mock(JsonObject.class);

        // Configure the mock to behave like an array
        Mockito.when(arrayObj.isArray()).thenReturn(true);
        Mockito.when(arrayObj.getArray()).thenReturn(Arrays.asList(element1, element2));

        // Use the test subclass to invoke the protected method
        TestMapResolver resolver = new TestMapResolver();
        resolver.callTraverseArray(arrayObj);

        // Verify that resolve was called exactly for the two elements in order
        assertEquals("resolve should be called for each array element",
                     Arrays.asList(element1, element2), resolver.resolved);
    }
}
