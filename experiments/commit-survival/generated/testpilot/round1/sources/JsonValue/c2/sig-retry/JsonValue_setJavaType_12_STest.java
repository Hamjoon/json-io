package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setJavaType_12_STest {

    /**
     * Concrete implementation of the abstract {@link JsonValue} class used only for testing.
     * It provides minimal implementations of the abstract methods so that an instance can be created.
     */
    private static class TestJsonValue extends JsonValue {
        TestJsonValue(Object value) {
            super(value);
        }

        @Override
        public Object getValue() {
            // Not needed for this test
            return null;
        }

        @Override
        public void setValue(Object value) {
            // Not needed for this test
        }
    }

    @Test
    public void testSetJavaType() throws Exception {
        // Create a concrete instance of the abstract class
        JsonValue jsonValue = new TestJsonValue(null);

        // Access the private 'javaType' field via reflection
        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);

        // Initially the javaType should be null
        assertNull("javaType should be null before setting", javaTypeField.get(jsonValue));

        // Set a concrete type and verify the field is updated
        jsonValue.setJavaType(String.class);
        assertEquals("javaType should be set to String.class", String.class, javaTypeField.get(jsonValue));

        // Change to another type and verify the update
        jsonValue.setJavaType(Integer.class);
        assertEquals("javaType should be updated to Integer.class", Integer.class, javaTypeField.get(jsonValue));

        // Setting the type to null should clear the field
        jsonValue.setJavaType(null);
        assertNull("javaType should be null after setting null", javaTypeField.get(jsonValue));
    }
}
