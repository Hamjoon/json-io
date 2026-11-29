package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import static org.junit.Assert.*;

public class JsonValue_setType_12_STest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: create a concrete JsonValue instance via an anonymous subclass
        JsonValue jsonValue = new JsonValue() {
            @Override
            public Object getValue() {
                return null;
            }

            @Override
            public void setValue(Object value) {
                // no‑op for this test
            }

            @Override
            public JsonValue deepCopy() {
                // simple shallow copy sufficient for the test
                return this;
            }
        };

        // Use reflection to access the private 'type' field
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Pre‑condition: the type field should be null for a new instance
        assertNull("Initial type should be null", typeField.get(jsonValue));

        // Act & Assert #1: set a concrete type and verify the field is updated
        Type stringType = String.class;
        jsonValue.setType(stringType);
        assertEquals("Type should be set to String.class", stringType, typeField.get(jsonValue));

        // Act & Assert #2: set another type (a generic List) and verify
        Type listType = java.util.List.class;
        jsonValue.setType(listType);
        assertEquals("Type should be set to List.class", listType, typeField.get(jsonValue));

        // Act & Assert #3: set the type back to null and verify the field is cleared
        jsonValue.setType(null);
        assertNull("Type should be cleared to null", typeField.get(jsonValue));
    }
}
