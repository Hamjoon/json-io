package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ObjectResolver#handleMissingField(JsonObject, Object, String)}.
 */
public class ObjectResolver_handleMissingField_3_SBDTest {

    /**
     * A concrete subclass of {@link ObjectResolver} that exposes the protected
     * {@code handleMissingField} method and captures calls to {@code storeMissingField}
     * for verification.
     */
    private static class TestResolver extends ObjectResolver {
        Object capturedTarget;
        String capturedField;
        Object capturedValue;

        TestResolver() {
            super(Mockito.mock(ReadOptions.class),
                  Mockito.mock(ReferenceTracker.class),
                  Mockito.mock(Converter.class));
        }

        // capture the call – the original method is protected, not necessarily overridden
        void storeMissingField(Object target, String field, Object value) {
            this.capturedTarget = target;
            this.capturedField = field;
            this.capturedValue = value;
        }

        /** Delegates to the protected method under test. */
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange: create a resolver and a mock JsonObject that returns a known target.
        TestResolver resolver = new TestResolver();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Object expectedTarget = new Object();
        Mockito.when(jsonObj.getTarget()).thenReturn(expectedTarget);
        String missingFieldName = "someMissingField";

        // Act: invoke the method with a null rhs (the simplest branch).
        resolver.invokeHandleMissingField(jsonObj, null, missingFieldName);

        // Assert: the resolver should have stored the missing field with a null value.
        assertSame("Target object should be the one returned by JsonObject#getTarget()", expectedTarget,
                resolver.capturedTarget);
        assertEquals("Missing field name should be recorded correctly", missingFieldName,
                resolver.capturedField);
        assertNull("Value stored for a null rhs should be null", resolver.capturedValue);
    }
}
