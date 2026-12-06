package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ObjectResolver#handleMissingField(JsonObject, Object, String)}.
 */
public class ObjectResolver_handleMissingField_3_SBTest {

    /**
     * Subclass of {@link ObjectResolver} that exposes the protected
     * {@code handleMissingField} method and captures calls to {@code storeMissingField}
     * for verification.
     */
    private static class TestResolver extends ObjectResolver {
        Object capturedTarget;
        String capturedField;
        Object capturedValue;

        /** Expose the protected method for testing. */
        void callHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        /** Capture the arguments that would be stored for a missing field. */
        @Override
        protected void storeMissingField(Object target, String fieldName, Object value) {
            this.capturedTarget = target;
            this.capturedField = fieldName;
            this.capturedValue = value;
        }

        // The following abstract methods are not needed for this test; provide dummy implementations.
        @Override
        protected Object createInstance(JsonObject jsonObj) { return null; }

        @Override
        protected Object readWithFactoryIfExists(Object obj, Injector injector) { return null; }

        @Override
        protected java.util.Map<Long, JsonObject> getReferences() { return java.util.Collections.emptyMap(); }

        @Override
        protected ReadOptions getReadOptions() { return new ReadOptions(); }

        @Override
        protected void push(JsonObject jsonObj) { /* no‑op for this test */ }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange: a mock JsonObject that returns a known target.
        Object expectedTarget = new Object();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);

        // The field name we will use for the test.
        String missingField = "someField";

        // Create the resolver under test.
        TestResolver resolver = new TestResolver();

        // Act: invoke the method with a null rhs (the "clear field" case).
        resolver.callHandleMissingField(jsonObj, null, missingField);

        // Assert: storeMissingField should have been called with the target,
        // the field name, and a null value.
        assertSame("Target object should be passed through unchanged", expectedTarget, resolver.capturedTarget);
        assertEquals("Field name should be passed unchanged", missingField, resolver.capturedField);
        assertNull("Value should be null when rhs is null", resolver.capturedValue);
    }
}
