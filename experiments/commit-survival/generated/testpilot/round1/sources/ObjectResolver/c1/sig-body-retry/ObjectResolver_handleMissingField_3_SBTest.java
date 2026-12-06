package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code handleMissingField} method of {@link ObjectResolver}.
 * The test verifies the branch where the supplied {@code rhs} value is {@code null},
 * which should result in a call to {@code storeMissingField} with a {@code null} value.
 */
public class ObjectResolver_handleMissingField_3_SBTest {

    /**
     * A concrete subclass of {@link ObjectResolver} that exposes the protected
     * {@code handleMissingField} method for testing and captures the arguments
     * passed to {@code storeMissingField}.
     */
    private static class TestResolver extends ObjectResolver {
        Object storedTarget;
        String storedField;
        Object storedValue;

        // Constructor matching the superclass requirements
        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
            super(readOptions, referenceTracker, converter);
        }

        // Expose the protected method
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        // Capture the values that would be stored for a missing field
        @Override
        protected void storeMissingField(Object target, String fieldName, Object value) {
            this.storedTarget = target;
            this.storedField = fieldName;
            this.storedValue = value;
        }

        // Minimal stub implementations for abstract / protected methods

        @Override
        protected Object readWithFactoryIfExists(Object obj, Injector injector) {
            return null;
        }

        @Override
        public JsonObject getReferences() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            return null;
        }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        TestResolver resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Object expectedTarget = new Object();
        Mockito.when(mockJson.getTarget()).thenReturn(expectedTarget);

        String missingField = "someField";

        // Act: invoke the method with a null rhs (the branch we want to test)
        resolver.invokeHandleMissingField(mockJson, null, missingField);

        // Assert: storeMissingField should have been called with the target,
        // the missing field name, and a null value.
        assertSame("Target object should be passed through unchanged", expectedTarget, resolver.storedTarget);
        assertEquals("Missing field name should be recorded", missingField, resolver.storedField);
        assertNull("Value stored for a null rhs should be null", resolver.storedValue);
    }
}
