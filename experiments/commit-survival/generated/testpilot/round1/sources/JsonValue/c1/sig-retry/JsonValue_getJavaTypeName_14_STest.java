package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_getJavaTypeName_14_STest {

    /**
     * Concrete implementation of the abstract {@link JsonValue} class
     * used solely for testing the {@code getJavaTypeName()} method.
     */
    private static class TestJsonValue extends JsonValue {
        @Override
        public Object getValue() {
            // Not used in this test
            return null;
        }

        @Override
        public void setValue(Object value) {
            // Not used in this test
        }
    }

    @Test
    public void testGetJavaTypeName() throws Exception {
        // Use the concrete subclass so we can instantiate it.
        JsonValue jsonValue = new TestJsonValue();

        // -----------------------------------------------------------------
        // Scenario 1: No explicit type set – the method should derive the
        // Java type name from the underlying value object.
        // -----------------------------------------------------------------
        Field valueField = JsonValue.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(jsonValue, "sample string");

        // Expected fully‑qualified class name for a String.
        assertEquals("java.lang.String", jsonValue.getJavaTypeName());

        // -----------------------------------------------------------------
        // Scenario 2: An explicit type string is supplied – the method must
        // return that string unchanged, even if the underlying value is of a
        // different type.
        // -----------------------------------------------------------------
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(jsonValue, "java.util.Date");

        // Change the underlying value to something else to prove the
        // explicit type takes precedence.
        valueField.set(jsonValue, 12345);

        // The method should now return the explicitly set type.
        assertEquals("java.util.Date", jsonValue.getJavaTypeName());

        // -----------------------------------------------------------------
        // Scenario 3: Both value and type are null – the method should
        // return null rather than throwing an exception.
        // -----------------------------------------------------------------
        typeField.set(jsonValue, null);
        valueField.set(jsonValue, null);
        assertNull(jsonValue.getJavaTypeName());
    }
}
