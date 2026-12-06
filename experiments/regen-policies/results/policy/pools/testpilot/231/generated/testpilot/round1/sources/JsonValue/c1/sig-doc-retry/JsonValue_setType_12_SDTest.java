package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SDTest {

    /**
     * A tiny concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract methods are implemented with no‑op behaviour – enough
     * to allow instantiation and testing of the concrete {@code setType} method.
     */
    private static class ConcreteJsonValue extends JsonValue {
        @Override
        public Object getValue() {
            return null;
        }

        @Override
        public void setValue(Object value) {
            // no‑op for the purpose of this test
        }

        @Override
        public Type getType() {
            // delegate to the protected field that {@code setType} manipulates
            // (the field is named "type" in the original source)
            try {
                Field f = JsonValue.class.getDeclaredField("type");
                f.setAccessible(true);
                return (Type) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetType() throws Exception {
        // Create a fresh JsonValue instance using the concrete subclass
        JsonValue jsonValue = new ConcreteJsonValue();

        // First type assignment
        Type firstType = String.class;
        jsonValue.setType(firstType);

        // Verify the internal 'type' field now holds the first type
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        assertEquals("The type should be set to String.class", firstType, typeField.get(jsonValue));

        // Second type assignment – change the type to something else
        Type secondType = List.class;   // using java.util.List as a different Type
        jsonValue.setType(secondType);

        // Verify the internal field reflects the new type
        assertEquals("The type should be updated to List.class", secondType, typeField.get(jsonValue));
    }
}
