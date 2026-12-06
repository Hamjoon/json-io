package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapResolver_traverseArray_3_SBTest {

    /**
     * Tests that {@code MapResolver#traverseArray(JsonObject)} returns immediately
     * when the supplied {@code JsonObject} contains an empty {@code items} array.
     * In this situation the method must **not** invoke {@code jsonObj.setFinished()}.
     */
    @Test
    public void testTraverseArray() throws Exception {
        // Arrange – create mocks for the collaborators
        JsonObject jsonObj = mock(JsonObject.class);
        ReferenceTracker refTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // JsonObject reports an empty items array
        when(jsonObj.getItems()).thenReturn(new Object[0]);

        // Use a concrete subclass that exposes the protected method
        TestResolver resolver = new TestResolver(refTracker, converter);

        // Act – invoke the method under test
        resolver.callTraverseArray(jsonObj);

        // Assert – setFinished must never be called because the method returns early
        verify(jsonObj, never()).setFinished();

        // Also verify that no other interactions (e.g., reference tracking or conversion)
        // were performed, confirming the early‑exit path.
        verifyNoMoreInteractions(jsonObj, refTracker, converter);
    }

    /**
     * Minimal concrete subclass of {@link MapResolver} that supplies the
     * required {@code getReferences()} and {@code getConverter()} implementations
     * and makes the protected {@code traverseArray} method publicly accessible for testing.
     */
    private static class TestResolver extends MapResolver {
        private final ReferenceTracker refTracker;
        private final Converter converter;

        TestResolver(ReferenceTracker refTracker, Converter converter) {
            this.refTracker = refTracker;
            this.converter = converter;
        }

        @Override
        protected ReferenceTracker getReferences() {
            return refTracker;
        }

        @Override
        protected Converter getConverter() {
            return converter;
        }

        /** Exposes the protected method for the test. */
        public void callTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }
    }
}
