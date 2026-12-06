package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ObjectResolver_handleMissingField_3_SBDTest {

    /**
     * Subclass of ObjectResolver that records calls to {@code storeMissingField}
     * so we can assert that {@code handleMissingField} behaves correctly.
     */
    private static class TestResolver extends ObjectResolver {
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

        @Override
        protected void storeMissingField(Object target, String missingField, Object value) {
            stored.add(new Record(target, missingField, value));
        }

        // expose the protected method for the test
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @Test
    public void testHandleMissingField() {
        // Arrange: create a dummy target object and a mocked JsonObject that returns it.
        Object target = new Object();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        TestResolver resolver = new TestResolver();

        // Act: invoke handleMissingField with a null rhs (the case we want to test).
        resolver.invokeHandleMissingField(jsonObj, null, "missingField");

        // Assert: exactly one record was stored, with the expected values.
        assertEquals("Exactly one missing field should be stored", 1, resolver.stored.size());

        TestResolver.Record rec = resolver.stored.get(0);
        assertSame("Target object should be the one from JsonObject", target, rec.target);
        assertEquals("Field name should be recorded correctly", "missingField", rec.field);
        assertNull("Value should be null when rhs is null", rec.value);
    }
}
