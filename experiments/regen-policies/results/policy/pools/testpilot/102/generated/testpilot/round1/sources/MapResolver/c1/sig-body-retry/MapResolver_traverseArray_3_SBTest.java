package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code MapResolver.traverseArray(JsonObject)} method.
 * The test verifies the early‑exit behaviour when the supplied {@code JsonObject}
 * contains an empty {@code items} array. In that case the method should:
 * <ul>
 *   <li>return without invoking {@code setArrayElement}</li>
 *   <li>still mark the {@code JsonObject} as finished by calling {@code setFinished()}</li>
 * </ul>
 */
public class MapResolver_traverseArray_3_SBTest {

    /**
     * A concrete subclass of {@link MapResolver} that exposes the protected
     * {@code traverseArray} method via a public wrapper and records calls to
     * {@code setArrayElement}. All other abstract/protected collaborators are
     * supplied as mocks.
     */
    private static class TestMapResolver extends MapResolver {
        // collaborators supplied by the test
        final ReferenceTracker mockRefTracker;
        final Converter mockConverter;

        // records of calls to setArrayElement
        final List<String> setArrayCalls = new ArrayList<>();

        TestMapResolver(ReferenceTracker refTracker, Converter converter) {
            // MapResolver requires a ReadOptions instance; use the default one.
            super(new ReadOptions(), refTracker, converter);
            this.mockRefTracker = refTracker;
            this.mockConverter = converter;
        }

        // expose the protected method for the test
        public void publicTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        // -----------------------------------------------------------------
        // Overridden collaborators used by traverseArray
        // -----------------------------------------------------------------
        @Override
        public ReferenceTracker getReferences() {
            return mockRefTracker;
        }

        @Override
        public Converter getConverter() {
            return mockConverter;
        }

        @Override
        protected void setArrayElement(Object target, int index, Object value) {
            setArrayCalls.add("index=" + index + ",value=" + value);
        }

        // The following methods are not exercised for the empty‑array case,
        // but they must exist to satisfy the abstract class contract.
        @Override
        protected void handleNestedArray(Object element, Class<?> componentType,
                                         Object target, int i) {
            // no‑op for this test
        }

        @Override
        public void push(JsonObject jsonObject) {
            // no‑op for this test
        }
    }

    @Test
    public void testTraverseArray() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a JsonObject mock that reports an empty items array
        // -----------------------------------------------------------------
        JsonObject jsonMock = mock(JsonObject.class);
        when(jsonMock.getItems()).thenReturn(new Object[0]); // empty array
        when(jsonMock.getTarget()).thenReturn(null);         // no explicit target

        // collaborators required by MapResolver
        ReferenceTracker refTrackerMock = mock(ReferenceTracker.class);
        Converter converterMock = mock(Converter.class);

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        TestMapResolver resolver = new TestMapResolver(refTrackerMock, converterMock);
        resolver.publicTraverseArray(jsonMock);

        // -----------------------------------------------------------------
        // Assert – verify expected interactions
        // -----------------------------------------------------------------
        // No calls to setArrayElement because there are no items
        assertTrue("setArrayElement should not be called for empty items",
                resolver.setArrayCalls.isEmpty());

        // JsonObject must be marked as finished even when there are no items
        verify(jsonMock, times(1)).setFinished();

        // No conversion or reference‑tracking activity should have occurred
        verifyNoInteractions(refTrackerMock);
        verifyNoInteractions(converterMock);
    }
}
