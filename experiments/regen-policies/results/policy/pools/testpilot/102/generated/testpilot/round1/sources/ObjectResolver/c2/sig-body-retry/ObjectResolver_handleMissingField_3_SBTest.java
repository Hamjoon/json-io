package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ObjectResolver#handleMissingField(JsonObject, Object, String)} method.
 * The test verifies the branch where the supplied value (rhs) is {@code null},
 * which should result in a call to {@code storeMissingField} with a {@code null} value.
 */
public class ObjectResolver_handleMissingField_3_SBTest {

    @Test
    public void testHandleMissingField() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // a dummy target object that the JsonObject will return
        final Object target = new Object();

        // mock JsonObject to return the dummy target when getTarget() is called
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // mock the constructor dependencies required by ObjectResolver
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // use a concrete subclass that records the arguments passed to storeMissingField
        TestResolver resolver = new TestResolver(readOptions, referenceTracker, converter);

        // ----- act -------------------------------------------------------------
        // invoke the protected method via a public wrapper in the subclass
        resolver.callHandleMissingField(jsonObj, null, "missingField");

        // ----- assert ----------------------------------------------------------
        // verify that storeMissingField was called with the expected arguments
        assertSame("Target object should be passed through unchanged", target, resolver.capturedTarget);
        assertEquals("Field name should be passed unchanged", "missingField", resolver.capturedField);
        assertNull("When rhs is null, the stored value must be null", resolver.capturedValue);
    }

    /**
     * Concrete subclass of {@link ObjectResolver} that makes the protected
     * {@code handleMissingField} method accessible and captures the arguments
     * passed to {@code storeMissingField}.
     */
    private static class TestResolver extends ObjectResolver {
        Object capturedTarget;
        String capturedField;
        Object capturedValue;

        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
            super(readOptions, referenceTracker, converter);
        }

        /** Public wrapper that forwards to the protected method under test. */
        void callHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        /** Override to capture the values that would be stored. */
        @Override
        protected void storeMissingField(Object target, String fieldName, Object value) {
            this.capturedTarget = target;
            this.capturedField = fieldName;
            this.capturedValue = value;
        }
    }
}
