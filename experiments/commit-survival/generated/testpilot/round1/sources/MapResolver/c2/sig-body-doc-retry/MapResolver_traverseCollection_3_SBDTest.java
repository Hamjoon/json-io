package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapResolver_traverseCollection_3_SBDTest {

    /**
     * Test that {@link MapResolver#traverseCollection(JsonObject)} correctly converts a
     * {@link JsonObject} element inside a collection when the element has a Java type that is
     * supported for conversion. The test verifies that the element in the underlying
     * array is replaced with the conversion result and that the appropriate lifecycle
     * methods on the {@link JsonObject} instances are invoked.
     */
    @Test
    public void testTraverseCollection() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the root JsonObject that represents the collection.
        JsonObject root = mock(JsonObject.class);

        // Create a mutable array that will be returned by root.getJsonArray().
        Object[] items = new Object[1];

        // Mock a JsonObject that will be the single element inside the collection.
        JsonObject element = mock(JsonObject.class);
        items[0] = element;

        // Configure the root to return the array.
        when(root.getJsonArray()).thenReturn(items);

        // The element has no reference id.
        when(element.getReferenceId()).thenReturn(null);

        // The element declares a target Java type (String) that is convertible.
        // getJavaType() returns a raw Class, so we need an unchecked cast.
        @SuppressWarnings("unchecked")
        Class<String> stringClass = (Class<String>) String.class;
        when(element.getJavaType()).thenReturn((Class) stringClass);

        // Mock the Converter used by MapResolver.
        Converter mockConverter = mock(Converter.class);
        // The converter claims it can convert Map -> String.
        when(mockConverter.isConversionSupportedFor(Map.class, String.class)).thenReturn(true);
        // When asked to convert, return a dummy string.
        when(mockConverter.convert(element, String.class)).thenReturn("converted-value");

        // Mock the other constructor arguments required by MapResolver.
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = mock(ReferenceTracker.class);

        // Create a concrete MapResolver that exposes the protected method and injects
        // our mocks.
        class TestMapResolver extends MapResolver {
            private final Converter injectedConverter;

            TestMapResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
                super(ro, rt, conv);
                this.injectedConverter = conv;
            }

            // The original method is public, so we keep the same visibility.
            @Override
            public Converter getConverter() {
                return injectedConverter;
            }

            // The original method is public.
            @Override
            public Map<Long, JsonObject> getReferences() {
                // No references are used in this test.
                return Collections.emptyMap();
            }

            // push is protected in the superclass – we keep it protected.
            @Override
            protected void push(JsonObject jsonObject) {
                // No‑op for this test – we only care about conversion.
            }
        }

        TestMapResolver resolver = new TestMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // ----- Act -----------------------------------------------------------
        resolver.traverseCollection(root);

        // ----- Assert --------------------------------------------------------
        // The element in the array should have been replaced by the conversion result.
        assertEquals("converted-value", items[0]);

        // Verify that the element was marked as finished.
        verify(element).setFinished();

        // Verify that the root JsonObject was marked as finished and its target cleared.
        verify(root).setFinished();
        verify(root).setTarget(null);
    }
}
