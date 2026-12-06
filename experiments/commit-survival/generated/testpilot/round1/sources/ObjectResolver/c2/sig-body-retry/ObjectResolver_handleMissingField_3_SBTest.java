package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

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
        public void storeMissingField(Object target, String fieldName, Object value) {
            this.capturedTarget = target;
            this.capturedField = fieldName;
            this.capturedValue = value;
        }

        // -----------------------------------------------------------------
        // Boiler‑plate implementations required by the abstract superclass.
        // -----------------------------------------------------------------
        public TestResolver() {
            super(
                Mockito.mock(ReadOptions.class),
                Mockito.mock(ReferenceTracker.class),
                Mockito.mock(Converter.class)
            );
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public Object readWithFactoryIfExists(Object obj, Injector injector) {
            return null;
        }

        @Override
        public Map<Long, JsonObject> getReferences() {
            return Collections.emptyMap();
        }

        @Override
        public ReadOptions getReadOptions() {
            // The mock passed to the super‑constructor is sufficient for the test.
            return super.getReadOptions();
        }

        @Override
        public void push(JsonObject jsonObj) {
            // no‑op for this test
        }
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
