package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code handleMissingField} method of {@link ObjectResolver}.
 * The test verifies the simple case where the supplied {@code rhs} value is {@code null},
 * which should result in a call to {@code storeMissingField} with a {@code null} value.
 */
public class ObjectResolver_handleMissingField_3_SBTest {

    /** Simple concrete subclass exposing the protected method and capturing storeMissingField calls. */
    private static class TestResolver extends ObjectResolver {
        Object capturedTarget;
        String capturedField;
        Object capturedValue;

        /** Constructor matching the superclass constructor. */
        public TestResolver() {
            // The superclass expects ReadOptions, ReferenceTracker and Converter.
            // For this test we can safely pass nulls because the overridden methods
            // never use them.
            super(null, null, null);
        }

        /** Expose the protected method for testing. */
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        /** Override to capture the arguments passed by handleMissingField. */
        @Override
        protected void storeMissingField(Object target, String fieldName, Object value) {
            this.capturedTarget = target;
            this.capturedField = fieldName;
            this.capturedValue = value;
        }

        // -----------------------------------------------------------------
        // The remaining abstract methods are not needed for this test;
        // provide dummy implementations with the correct visibility.
        // -----------------------------------------------------------------
        @Override
        public Object readWithFactoryIfExists(Object obj, Injector injector) {
            return null;
        }

        @Override
        public JsonObject getReferences() {
            return null;
        }

        @Override
        public ObjectResolver.ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public void push(JsonObject jsonObj) {
            // no‑op
        }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange
        Object target = new Object();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        TestResolver resolver = new TestResolver();

        // Act: invoke the method with rhs == null
        resolver.invokeHandleMissingField(jsonObj, null, "missingField");

        // Assert: storeMissingField should have been called with the target, field name and null value
        assertSame("Target object should be passed through unchanged", target, resolver.capturedTarget);
        assertEquals("Field name should be recorded correctly", "missingField", resolver.capturedField);
        assertNull("Value should be null when rhs is null", resolver.capturedValue);
    }
}
