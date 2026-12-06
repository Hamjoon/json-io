package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.References;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ObjectResolver_handleMissingField_3_SBDTest {

    /**
     * Subclass of ObjectResolver that records calls to {@code storeMissingField}
     * and exposes a public method to invoke the protected {@code handleMissingField}.
     */
    private static class TestResolver extends ObjectResolver {
        static class Captured {
            final Object target;
            final String field;
            final Object value;

            Captured(Object target, String field, Object value) {
                this.target = target;
                this.field = field;
                this.value = value;
            }
        }

        final List<Captured> captured = new ArrayList<>();

        /** ctor matching the current ObjectResolver signature */
        TestResolver() {
            super(null, null, null);   // ReadOptions, ReferenceTracker, Converter – not needed for this test
        }

        // expose the protected method for testing
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        // intercept the storage of missing fields
        @Override
        public void storeMissingField(Object target, String field, Object value) {
            captured.add(new Captured(target, field, value));
        }

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract / required methods.
        // They are never exercised by the test, so simple stubs are fine.
        // -----------------------------------------------------------------
        @Override
        public Object readWithFactoryIfExists(Object rhs, Object ignored) {
            return null;
        }

        @Override
        public References getReferences() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public Object createInstance(JsonObject jObj) {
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
        TestResolver resolver = new TestResolver();
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Object target = new Object();
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // Act – case 1: rhs is null (should store null value)
        resolver.invokeHandleMissingField(jsonObj, null, "nullField");

        // Assert – first capture
        assertEquals(1, resolver.captured.size());
        TestResolver.Captured c1 = resolver.captured.get(0);
        assertSame(target, c1.target);
        assertEquals("nullField", c1.field);
        assertNull(c1.value);

        // Act – case 2: rhs is a non‑null primitive wrapper (e.g., Integer)
        resolver.invokeHandleMissingField(jsonObj, Integer.valueOf(42), "intField");

        // Assert – second capture
        assertEquals(2, resolver.captured.size());
        TestResolver.Captured c2 = resolver.captured.get(1);
        assertSame(target, c2.target);
        assertEquals("intField", c2.field);
        assertEquals(Integer.valueOf(42), c2.value);
    }
}
