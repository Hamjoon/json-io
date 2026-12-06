package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link MapResolver}.
 * The test verifies that primitive values, {@code null}, and reference objects are
 * correctly added to the target collection.
 */
public class MapResolver_traverseCollection_4_SBTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- Arrange ---------------------------------------------------------

        // Mock the outer JsonObject that represents the collection.
        JsonObject outer = mock(JsonObject.class);
        // The collection is initially null, forcing MapResolver to create it.
        when(outer.isFinished()).thenReturn(false);
        when(outer.getTarget()).thenReturn(null);

        // Create a mock JsonObject that will act as a reference element.
        JsonObject refElement = mock(JsonObject.class);
        when(refElement.getReferenceId()).thenReturn(1L);
        // No target yet – it will be resolved via the References mock.
        when(refElement.getTarget()).thenReturn(null);

        // Items array: a String, a null, and the reference element.
        Object[] items = new Object[] { "hello", null, refElement };
        when(outer.getItems()).thenReturn(items);

        // Mock the reference that the refElement points to.
        JsonObject resolvedRef = new JsonObject();
        resolvedRef.setTarget("refTarget");

        // Mock the References container used by MapResolver.
        MapResolver.References referencesMock = mock(MapResolver.References.class);
        when(referencesMock.getOrThrow(1L)).thenReturn(resolvedRef);

        // Mock the ReadOptions used by MapResolver.
        MapResolver.ReadOptions readOptionsMock = mock(MapResolver.ReadOptions.class);
        // No class is considered non‑referenceable for this test.
        when(readOptionsMock.isNonReferenceableClass(any())).thenReturn(false);

        // Create a concrete MapResolver subclass that supplies the mocked collaborators
        // and creates a simple ArrayList as the collection instance.
        MapResolver resolver = new MapResolver() {
            @Override
            protected Object createInstance(JsonObject jsonObj) {
                // Create a fresh ArrayList and store it as the target of the JsonObject.
                java.util.List<Object> list = new java.util.ArrayList<>();
                jsonObj.setTarget(list);
                return list;
            }

            @Override
            protected References getReferences() {
                return referencesMock;
            }

            @Override
            protected ReadOptions getReadOptions() {
                return readOptionsMock;
            }

            @Override
            protected void traverseSpecificType(JsonObject jsonObj) {
                // No‑op for this test.
            }

            @Override
            protected void push(JsonObject jsonObj) {
                // No‑op for this test.
            }
        };

        // ----- Act -------------------------------------------------------------

        // Invoke the protected method via reflection.
        java.lang.reflect.Method method = MapResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        method.setAccessible(true);
        method.invoke(resolver, outer);

        // ----- Assert ----------------------------------------------------------

        // Capture the collection that was set as the target of the outer JsonObject.
        ArgumentCaptor<java.util.List> listCaptor = ArgumentCaptor.forClass(java.util.List.class);
        verify(outer).setTarget(listCaptor.capture());
        java.util.List<?> resultList = listCaptor.getValue();

        // Verify the collection contents.
        assertEquals("Resulting collection should have three elements", 3, resultList.size());
        assertEquals("First element should be the original string", "hello", resultList.get(0));
        assertNull("Second element should be null", resultList.get(1));
        assertEquals("Third element should be the resolved reference target", "refTarget", resultList.get(2));

        // Ensure the JsonObject is marked as finished.
        verify(outer).setFinished();
    }
}
