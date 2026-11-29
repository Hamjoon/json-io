package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;

import static org.junit.Assert.*;

public class ObjectResolver_handleMissingField_3_SBTest {

    @Test
    public void testHandleMissingField() {
        // Arrange – a target object that the JsonObject will return
        Object target = new HashMap<>();

        // Mock a JsonObject that returns the target when getTarget() is called
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // Mock the dependencies required by ObjectResolver's constructor
        ReadOptions readOptions   = Mockito.mock(ReadOptions.class);
        ReferenceTracker tracker = Mockito.mock(ReferenceTracker.class);
        Converter converter      = Mockito.mock(Converter.class);

        // Use a concrete subclass of ObjectResolver that captures the arguments
        // passed to storeMissingField
        TestResolver resolver = new TestResolver(readOptions, tracker, converter);

        // Act – invoke the protected method with a null rhs (the “clear field” case)
        resolver.callHandleMissingField(jsonObj, null, "missingField");

        // Assert – the captured values should match the expectations
        assertSame("Target object should be passed through unchanged", target, resolver.capturedTarget);
        assertEquals("Field name should be passed unchanged", "missingField", resolver.capturedField);
        assertNull("Value should be null when rhs is null", resolver.capturedValue);
    }

    /**
     * Subclass of ObjectResolver that overrides storeMissingField so we can
     * verify that handleMissingField forwards the correct arguments.
     */
    private static class TestResolver extends ObjectResolver {
        Object capturedTarget;
        String capturedField;
        Object capturedValue;

        TestResolver(ReadOptions readOptions, ReferenceTracker tracker, Converter converter) {
            super(readOptions, tracker, converter);
        }

        @Override
        protected void storeMissingField(Object target, String field, Object value) {
            this.capturedTarget = target;
            this.capturedField = field;
            this.capturedValue = value;
        }

        /**
         * Exposes the protected {@code handleMissingField} method for the test.
         */
        void callHandleMissingField(JsonObject jsonObj, Object rhs, String field) {
            super.handleMissingField(jsonObj, rhs, field);
        }

        // The other abstract/protected methods of ObjectResolver are not needed
        // for this particular test, so we inherit the default (no‑op) behaviour.
    }
}
