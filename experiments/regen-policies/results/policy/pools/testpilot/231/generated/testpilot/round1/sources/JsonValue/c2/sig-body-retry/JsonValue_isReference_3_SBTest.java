package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isReference()} method.
 */
public class JsonValue_isReference_3_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * required for the test. All type‑checking methods return {@code false}
     * because they are irrelevant for the {@code isReference()} behaviour.
     */
    private static class TestJsonValue extends JsonValue {
        private Object value;

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }

        @Override
        public boolean isObject() {
            return false;
        }

        @Override
        public boolean isArray() {
            return false;
        }

        @Override
        public boolean isString() {
            return false;
        }

        @Override
        public boolean isNumber() {
            return false;
        }

        @Override
        public boolean isBoolean() {
            return false;
        }

        @Override
        public boolean isNull() {
            return false;
        }
    }

    @Test
    public void testIsReference() throws Exception {
        // Create a JsonValue with no reference id – should not be a reference.
        JsonValue jsonValue = new TestJsonValue();
        assertFalse("JsonValue without refId should not be a reference", jsonValue.isReference());

        // Use reflection to inject a non‑null refId into the JsonValue instance.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, "myRefId");

        // Now the JsonValue should report that it is a reference.
        assertTrue("JsonValue with non‑null refId should be a reference", jsonValue.isReference());
    }
}
