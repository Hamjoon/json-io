package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a mock {@link JsonArray} that represents an array containing two child
 * {@code JsonObject}s. By using a concrete {@link ObjectResolver} subclass that records
 * calls to {@code traverse(JsonObject)} we verify that the {@code traverse(JsonObject)}
 * method is invoked exactly once for each child element.
 */
public class ObjectResolver_traverseArray_5_STest {

    /**
     * A small {@link ObjectResolver} subclass that records every call to the protected
     * {@code traverse(JsonObject)} method.
     */
    private static class RecordingResolver extends ObjectResolver {
        final List<JsonObject> traversed = new ArrayList<>();

        RecordingResolver(ReadOptions readOptions,
                          ReferenceTracker referenceTracker,
                          Converter converter) {
            super(readOptions, referenceTracker, converter);
        }

        @Override
        protected void traverse(JsonObject json) {
            traversed.add(json);
        }
    }

    @Test
    public void testTraverseArray() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // Mock the collaborators required by the ObjectResolver constructor.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Create the resolver that records calls to traverse().
        RecordingResolver resolver = new RecordingResolver(
                mockReadOptions, mockReferenceTracker, mockConverter);

        // Mock the child JsonObjects that would appear inside the array.
        JsonObject child1 = Mockito.mock(JsonObject.class);
        JsonObject child2 = Mockito.mock(JsonObject.class);
        List<JsonObject> children = Arrays.asList(child1, child2);

        // Mock a JsonArray (a JsonObject that represents an array) and stub its behaviour.
        JsonArray arrayJson = Mockito.mock(JsonArray.class);
        Mockito.when(arrayJson.isArray()).thenReturn(true);
        Mockito.when(arrayJson.getArray()).thenReturn(children);

        // ----- act -------------------------------------------------------------

        // Use reflection to call the protected method.
        Method traverseArrayMethod = ObjectResolver.class
                .getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArrayMethod.setAccessible(true);
        traverseArrayMethod.invoke(resolver, arrayJson);

        // ----- assert ----------------------------------------------------------

        // Verify that traverse was called once for each child element, in order.
        assertEquals("Exactly two elements should have been traversed", 2, resolver.traversed.size());
        assertSame("First traversed element should be child1", child1, resolver.traversed.get(0));
        assertSame("Second traversed element should be child2", child2, resolver.traversed.get(1));
    }
}
