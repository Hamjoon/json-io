package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link MapResolver}.
 * The test creates a concrete subclass that exposes the method and overrides
 * {@code setArrayElement} to capture the values that would be written into the
 * target array.  Mocks are used for {@link JsonObject}, {@link Converter} and
 * {@link ReferenceTracker} to isolate the method under test.
 */
public class MapResolver_traverseArray_3_SBTest {

    @Test
    public void testTraverseArray() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock JsonObject to return a simple Object[] as items and no target.
        JsonObject mockJson = mock(JsonObject.class);
        Object[] items = new Object[] { "hello", 42, null };
        when(mockJson.getItems()).thenReturn(items);
        when(mockJson.getTarget()).thenReturn(null);
        // setFinished() should be called once at the end of traversal.
        doNothing().when(mockJson).setFinished();

        // Mock Converter – report that no conversion is supported for any element.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.isConversionSupportedFor(any(Class.class), any(Class.class))).thenReturn(false);
        // The convert method should never be called; if it is, return null.
        when(mockConverter.convert(any(), any())).thenReturn(null);

        // Mock ReferenceTracker – not used in this simple scenario.
        ReferenceTracker mockRefTracker = mock(ReferenceTracker.class);

        // Create a concrete MapResolver subclass that exposes the protected method
        // and captures calls to setArrayElement.
        class TestMapResolver extends MapResolver {
            final List<Object[]> captured = new ArrayList<>();

            TestMapResolver() {
                // Inject the mocked dependencies via reflection (MapResolver uses
                // protected getters, so we override them).
                Injector.inject(this, "converter", mockConverter);
                Injector.inject(this, "referenceTracker", mockRefTracker);
            }

            @Override
            protected void setArrayElement(Object target, int index, Object value) {
                captured.add(new Object[]{ target, index, value });
            }

            @Override
            protected ReferenceTracker getReferences() {
                return mockRefTracker;
            }

            @Override
            protected Converter getConverter() {
                return mockConverter;
            }

            void callTraverseArray(JsonObject json) {
                // The method under test is protected; we can call it directly here.
                super.traverseArray(json);
            }
        }

        TestMapResolver resolver = new TestMapResolver();

        // ----- Act -----------------------------------------------------------
        resolver.callTraverseArray(mockJson);

        // ----- Assert ---------------------------------------------------------
        // Verify that setArrayElement was called three times with the expected values.
        assertEquals("Expected three setArrayElement calls", 3, resolver.captured.size());

        // The target used by traverseArray when jsonObj.getTarget() is null is the items array itself.
        Object targetArray = items;

        // Validate each captured call.
        for (int i = 0; i < items.length; i++) {
            Object[] call = resolver.captured.get(i);
            assertSame("Target array should be the original items array", targetArray, call[0]);
            assertEquals("Index should match iteration", i, call[1]);
            assertSame("Value should be the original element", items[i], call[2]);
        }

        // Verify that jsonObj.setFinished() was invoked exactly once.
        verify(mockJson, times(1)).setFinished();
    }
}
