package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * sufficient for exercising {@code setReferenceId}.
     */
    private static class ConcreteJsonValue extends JsonValue {
        private Object value;
        private String type;

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }

        @Override
        public String getType() {
            return type;
        }

        @Override
        public void setType(String type) {
            this.type = type;
        }
    }

    @Test
    public void testSetReferenceId() throws Exception {
        // Create a JsonValue instance using a concrete subclass
        JsonValue jsonValue = new ConcreteJsonValue();

        // Set a non‑null reference id and verify the private field is updated
        Long expectedId = 123L;
        jsonValue.setReferenceId(expectedId);

        Field refIdField = JsonValue.class.getDeclaredField("referenceId");
        refIdField.setAccessible(true);
        Object actualId = refIdField.get(jsonValue);
        assertEquals("Reference id should be set to the supplied value", expectedId, actualId);

        // Set the reference id to null and verify the field is cleared
        jsonValue.setReferenceId(null);
        Object clearedId = refIdField.get(jsonValue);
        assertNull("Reference id should be null after setting null", clearedId);
    }
}
