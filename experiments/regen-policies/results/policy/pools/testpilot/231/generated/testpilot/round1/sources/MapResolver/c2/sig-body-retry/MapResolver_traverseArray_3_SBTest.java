package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code MapResolver.traverseArray(JsonObject)} method.
 * The test creates a concrete subclass of {@code MapResolver} that exposes the
 * method and overrides the helper methods so that their interactions can be
 * observed.  The scenario exercised is:
 * <ul>
 *   <li>A non‑null {@code JsonObject} element without a reference id.</li>
 *   <li>The element's raw type is {@code DummyTarget.class}.</li>
 *   <li>The {@code Converter} reports that it can convert a {@code Map} to
 *       {@code DummyTarget} and returns a dummy instance.</li>
 *   <li>The element is therefore converted and stored into the target array,
 *       and {@code JsonObject#setFinished()} is invoked.</li>
 * </ul>
 */
public class MapResolver_traverseArray_3_SBTest {

    /** Simple dummy target type used for conversion verification. */
    public static class DummyTarget { }

    /** Concrete MapResolver that records calls to the protected helpers. */
    private static class TestableMapResolver extends MapResolver {
        private final ReferenceTracker refTracker;
        private final Converter converter;
        private Object capturedTarget;
        private int capturedIndex;
        private Object capturedValue;

        TestableMapResolver(ReadOptions readOptions,
                            ReferenceTracker refTracker,
                            Converter converter) {
            super(readOptions, refTracker, converter);
            this.refTracker = refTracker;
            this.converter = converter;
        }

        /** Expose the protected method for the test. */
        public void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override
        public ReferenceTracker getReferences() {
            return refTracker;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }

        @Override
        public void setArrayElement(Object target, int i, Object value) {
            // Record the parameters so the test can assert on them.
            this.capturedTarget = target;
            this.capturedIndex = i;
            this.capturedValue = value;
        }

        // The other helpers are not exercised in this test; provide empty bodies.
        @Override
        public void handleNestedArray(Object element, Class<?> componentType,
                                      Object target, int i) { /* no‑op */ }

        @Override
        public void push(JsonObject jsonObject) { /* no‑op */ }
    }

    @Test
    public void testTraverseArray() throws Exception {
        // ----- Arrange ---------------------------------------------------------

        // Mock the inner JsonObject that will be an element of the array.
        JsonObject elementJson = mock(JsonObject.class);
        when(elementJson.getReferenceId()).thenReturn(null);               // no reference
        // getRawType() returns a java.lang.reflect.Type; Class implements that.
        when(elementJson.getRawType()).thenReturn((Class<?>) DummyTarget.class);
        // isArray() is only consulted when element is a JsonObject; return false.
        when(elementJson.isArray()).thenReturn(false);

        // Mock the container JsonObject that holds the items array.
        JsonObject containerJson = mock(JsonObject.class);
        Object[] items = new Object[] { elementJson };
        when(containerJson.getItems()).thenReturn(items);
        when(containerJson.getTarget()).thenReturn(null);                 // target defaults to items
        // setFinished() will be verified later.
        doNothing().when(containerJson).setFinished();

        // Mock the Converter.
        Converter converter = mock(Converter.class);
        // The resolver will ask: can we convert Map -> DummyTarget ?
        when(converter.isConversionSupportedFor(Map.class, DummyTarget.class))
                .thenReturn(true);
        // The conversion itself returns a new DummyTarget instance.
        DummyTarget converted = new DummyTarget();
        when(converter.convert(elementJson, DummyTarget.class)).thenReturn(converted);

        // Mock the ReferenceTracker – not used in this particular path.
        ReferenceTracker refTracker = mock(ReferenceTracker.class);

        // Mock ReadOptions – required by MapResolver constructor but not used here.
        ReadOptions readOptions = mock(ReadOptions.class);

        // Create the testable resolver.
        TestableMapResolver resolver = new TestableMapResolver(readOptions, refTracker, converter);

        // ----- Act -------------------------------------------------------------

        resolver.callTraverseArray(containerJson);

        // ----- Assert ----------------------------------------------------------

        // Verify that the element was converted and stored at index 0.
        assertThat("Target array should be the original items array",
                resolver.capturedTarget, sameInstance(items));
        assertEquals("Index should be 0", 0, resolver.capturedIndex);
        assertThat("Stored value should be the converted DummyTarget instance",
                resolver.capturedValue, sameInstance(converted));

        // Verify that the element JsonObject was marked as finished.
        verify(elementJson, times(1)).setFinished();

        // Verify that the container JsonObject was marked as finished.
        verify(containerJson, times(1)).setFinished();
    }
}
