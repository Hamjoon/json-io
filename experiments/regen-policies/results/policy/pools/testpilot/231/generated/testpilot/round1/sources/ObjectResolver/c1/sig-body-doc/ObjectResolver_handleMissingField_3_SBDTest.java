package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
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

        // expose the protected method for testing
        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            super.handleMissingField(jsonObj, rhs, missingField);
        }

        // intercept the storage of missing fields
        @Override
        protected void storeMissingField(Object target, String field, Object value) {
            captured.add(new Captured(target, field, value));
        }

        // the remaining protected methods are not needed for the scenarios we test,
        // so we provide minimal stubs that will never be called.
        @Override
        protected Object readWithFactoryIfExists(Object rhs, Object ignored) {
            return null;
        }

        @Override
        protected References getReferences() {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        protected ReadOptions getReadOptions() {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        protected Object createInstance(JsonObject jObj) {
            throw new UnsupportedOperationException("Not used in this test");
        }

        @Override
        protected void push(JsonObject jsonObj) {
            throw new UnsupportedOperationException("Not used in this test");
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
