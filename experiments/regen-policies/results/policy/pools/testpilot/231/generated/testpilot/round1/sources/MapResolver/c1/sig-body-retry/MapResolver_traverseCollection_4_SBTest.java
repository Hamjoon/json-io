package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.ArrayList;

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
        when(outer.isFinished()).thenReturn(false);
        when(outer.getTarget()).thenReturn(null);

        // Mock a JsonObject that will act as a reference element.
        JsonObject refElement = mock(JsonObject.class);
        when(refElement.getReferenceId()).thenReturn(1L);
        when(refElement.getTarget()).thenReturn(null);

        // Items array: a String, a null, and the reference element.
        Object[] items = new Object[] { "hello", null, refElement };
        when(outer.getItems()).thenReturn(items);

        // Mock the reference that the refElement points to.
        JsonObject resolvedRef = new JsonObject();
        resolvedRef.setTarget("refTarget");

        // Mock the References container used by MapResolver.
        References referencesMock = mock(References.class);
        when(referencesMock.getOrThrow(1L)).thenReturn(resolvedRef);

        // Mock the ReadOptions used by MapResolver.
        ReadOptions readOptionsMock = mock(ReadOptions.class);
        when(readOptionsMock.isNonReferenceableClass(any())).thenReturn(false);

        // Mock other collaborators required by the MapResolver constructor.
        ReferenceTracker referenceTrackerMock = mock(ReferenceTracker.class);
        Converter converterMock = mock(Converter.class);

        // Create a concrete MapResolver that creates an ArrayList as the collection.
        MapResolver baseResolver = new MapResolver(readOptionsMock, referenceTrackerMock, converterMock) {
            @Override
            protected Object createInstance(JsonObject jsonObj) {
                List<Object> list = new ArrayList<>();
                jsonObj.setTarget(list);
                return list;
            }
        };

        // Spy the resolver so we can stub methods that are not relevant for this test.
        MapResolver resolver = spy(baseResolver);
        // Stub the collaborators that the base class would otherwise obtain.
        doReturn(referencesMock).when(resolver).getReferences();
        doReturn(readOptionsMock).when(resolver).getReadOptions();
        // push and traverseSpecificType are public in Resolver; make them no‑ops.
        doNothing().when(resolver).push(any(JsonObject.class));
        doNothing().when(resolver).traverseSpecificType(any(JsonObject.class));

        // ----- Act -------------------------------------------------------------

        // Invoke the protected method via reflection.
        java.lang.reflect.Method method = MapResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        method.setAccessible(true);
        method.invoke(resolver, outer);

        // ----- Assert ----------------------------------------------------------

        // Capture the collection that was set as the target of the outer JsonObject.
        ArgumentCaptor<List> listCaptor = ArgumentCaptor.forClass(List.class);
        verify(outer).setTarget(listCaptor.capture());
        List<?> resultList = listCaptor.getValue();

        // Verify the collection contents.
        assertEquals("Resulting collection should have three elements", 3, resultList.size());
        assertEquals("First element should be the original string", "hello", resultList.get(0));
        assertNull("Second element should be null", resultList.get(1));
        assertEquals("Third element should be the resolved reference target", "refTarget", resultList.get(2));

        // Ensure the JsonObject is marked as finished.
        verify(outer).setFinished();
    }
}
