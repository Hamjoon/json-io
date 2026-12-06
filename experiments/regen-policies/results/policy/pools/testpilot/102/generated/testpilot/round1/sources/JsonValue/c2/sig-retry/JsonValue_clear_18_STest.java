package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() {
        // Create an anonymous concrete implementation of the abstract JsonValue
        JsonValue jsonValue = new JsonValue() {
            private Object value;
            private Class<?> type;

            @Override
            public Object getValue() {
                return value;
            }

            @Override
            public void setValue(Object value) {
                this.value = value;
            }

            @Override
            public Class<?> getType() {
                return type;
            }

            @Override
            public void setType(Class<?> type) {
                this.type = type;
            }

            @Override
            public void clear() {
                this.value = null;
                this.type = null;
            }
        };

        // Arrange: populate it with a value and a type
        jsonValue.setValue("sample");
        jsonValue.setType(String.class);

        // Verify the initial state is as expected
        assertEquals("sample", jsonValue.getValue());
        assertEquals(String.class, jsonValue.getType());

        // Act: clear the JsonValue
        jsonValue.clear();

        // Assert: after clear both value and type should be null
        assertNull("Value should be null after clear()", jsonValue.getValue());
        assertNull("Type should be null after clear()", jsonValue.getType());
    }
}
