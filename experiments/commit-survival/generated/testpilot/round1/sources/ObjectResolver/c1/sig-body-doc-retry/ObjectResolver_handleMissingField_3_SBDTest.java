package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Fixed test for {@code ObjectResolver.handleMissingField}.
 * <p>
 * The original test failed because {@code ObjectResolver} does not have a no‑arg constructor.
 * It requires {@code ReadOptions}, {@code ReferenceTracker} and {@code Converter} instances.
 * The fixed version supplies mocked instances of those dependencies and provides a concrete
 * subclass that records calls to {@code storeMissingField}.
 */
public class ObjectResolver_handleMissingField_3_SBDTest {

    /**
     * Subclass of {@link ObjectResolver} that records calls to {@code storeMissingField}
     * so the test can verify the behaviour of {@code handleMissingField}.
     */
    private static class TestResolver extends ObjectResolver {
        /** Simple record holder for the arguments passed to {@code storeMissingField}. */
        static class Record {
            final Object target;
            final String field;
            final Object value;

            Record(Object target, String field, Object value) {
                this.target = target;
                this.field = field;
                this.value = value;
            }
        }

        final List<Record> stored = new ArrayList<>();

        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
            super(readOptions, referenceTracker, converter);
        }

        @Override
        protected void storeMissingField(Object target, String missingField, Object value) {
            stored.add(new Record(target, missingField, value));
        }

        /** Expose the protected {@code handleMissingField} method for the test. */
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @Test
    public void testHandleMissingField() {
        // ----- arrange -------------------------------------------------------
        // Mock the collaborators required by ObjectResolver.
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Create the test resolver.
        TestResolver resolver = new TestResolver(readOptions, referenceTracker, converter);

        // Mock a JsonObject that returns a known target instance.
        Object target = new Object();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // ----- act -----------------------------------------------------------
        // Call the method under test with a null rhs (the situation we want to verify).
        resolver.invokeHandleMissingField(jsonObj, null, "missingField");

        // ----- assert ---------------------------------------------------------
        // Exactly one call to storeMissingField should have been recorded.
        assertEquals("Exactly one missing field should be stored", 1, resolver.stored.size());

        TestResolver.Record rec = resolver.stored.get(0);
        assertSame("Target object should be the one from JsonObject", target, rec.target);
        assertEquals("Field name should be recorded correctly", "missingField", rec.field);
        assertNull("Value should be null when rhs is null", rec.value);
    }
}
