package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the protected {@code MapResolver.traverseCollection(JsonObject)} method.
 */
public class MapResolver_traverseCollection_3_SBTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- Mocks & Stubs -------------------------------------------------
        // Mock Converter (inner class of MapResolver)
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.isConversionSupportedFor(eq(Map.class), eq(String.class))).thenReturn(true);
        when(mockConverter.isConversionSupportedFor(eq(Map.class), eq(Integer.class))).thenReturn(true);
        when(mockConverter.convert(any(JsonObject.class), eq(String.class))).thenReturn("convertedString");
        when(mockConverter.convert(any(JsonObject.class), eq(Integer.class))).thenReturn(42);

        // JsonObject that will be inside the collection and needs conversion
        JsonObject convertibleElement = mock(JsonObject.class);
        when(convertibleElement.getReferenceId()).thenReturn(null);
        when(convertibleElement.getJavaType()).thenReturn(String.class);
        // setFinished() is void – we just verify it later
        doNothing().when(convertibleElement).setFinished();

        // JsonObject that is a reference to another JsonObject
        JsonObject referenceElement = mock(JsonObject.class);
        when(referenceElement.getReferenceId()).thenReturn(1L); // points to refId = 1

        // The referenced JsonObject (the target of the reference)
        JsonObject referencedObject = mock(JsonObject.class);
        when(referencedObject.getJavaType()).thenReturn(Integer.class);
        when(referencedObject.getTarget()).thenReturn(42);
        doNothing().when(referencedObject).setFinishedTarget(eq(42), eq(true));

        // Map of references used by MapResolver
        Map<Long, JsonObject> references = new HashMap<>();
        references.put(1L, referencedObject);

        // The outer JsonObject that represents the collection itself
        JsonObject collectionObject = mock(JsonObject.class);
        Object[] items = new Object[]{convertibleElement, referenceElement};
        when(collectionObject.getJsonArray()).thenReturn(items);
        // setFinished() and setTarget(null) are void – we verify later
        doNothing().when(collectionObject).setFinished();
        doNothing().when(collectionObject).setTarget(null);

        // ----- Testable MapResolver -----------------------------------------
        // Subclass MapResolver to expose the protected method and inject mocks
        MapResolver resolver = new MapResolver() {
            @Override
            protected Converter getConverter() {
                return mockConverter;
            }

            @Override
            protected Map<Long, JsonObject> getReferences() {
                return references;
            }

            // push is not exercised in this test, but we provide a no‑op implementation
            @Override
            protected void push(JsonObject obj) {
                // no‑op for this test
            }
        };

        // Use reflection to call the protected method
        Method traverseMethod = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverseMethod.setAccessible(true);
        traverseMethod.invoke(resolver, collectionObject);

        // ----- Assertions ----------------------------------------------------
        // Verify conversion of the first element
        verify(mockConverter, times(1)).convert(eq(convertibleElement), eq(String.class));
        verify(convertibleElement, times(1)).setFinished();
        assertEquals("convertedString", items[0]);

        // Verify reference handling for the second element
        verify(referencedObject, times(1)).setFinishedTarget(eq(42), eq(true));
        assertEquals(42, items[1]);

        // Verify that the collection JsonObject was marked finished and its target cleared
        verify(collectionObject, times(1)).setFinished();
        verify(collectionObject, times(1)).setTarget(null);
    }
}
