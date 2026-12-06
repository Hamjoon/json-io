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
     * JsonObject element inside a collection when the element has a Java type that is
     * supported for conversion. The test verifies that the element in the underlying
     * array is replaced with the conversion result and that the appropriate lifecycle
     * methods on the JsonObject instances are invoked.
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
        when(element.getJavaType()).thenReturn(String.class);

        // Mock the Converter used by MapResolver.
        Converter mockConverter = mock(Converter.class);
        // The converter claims it can convert Map -> String.
        when(mockConverter.isConversionSupportedFor(Map.class, String.class)).thenReturn(true);
        // When asked to convert, return a dummy string.
        when(mockConverter.convert(element, String.class)).thenReturn("converted-value");

        // Create a concrete MapResolver that exposes the protected method and injects
        // our mocks.
        class TestMapResolver extends MapResolver {
            private final Converter converter;

            TestMapResolver(Converter converter) {
                this.converter = converter;
            }

            @Override
            protected Converter getConverter() {
                return converter;
            }

            @Override
            protected Map<Long, JsonObject> getReferences() {
                // No references are used in this test.
                return Collections.emptyMap();
            }

            @Override
            protected void push(JsonObject jsonObject) {
                // No-op for this test – we only care about conversion.
            }
        }

        TestMapResolver resolver = new TestMapResolver(mockConverter);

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
