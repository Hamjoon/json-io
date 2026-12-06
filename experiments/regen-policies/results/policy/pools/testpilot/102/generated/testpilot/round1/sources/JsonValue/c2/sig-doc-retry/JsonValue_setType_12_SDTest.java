package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_setType_12_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract methods are overridden with no‑op implementations – the
     * test only needs to exercise the {@code setType} method which is already
     * concrete in the base class.
     */
    private static class TestJsonValue extends JsonValue {
        public TestJsonValue(Object value) {
            // All constructor arguments are passed as {@code null} because the
            // test does not depend on any of the auxiliary fields.
            super(value,
                  null,   // Type
                  null,   // JsonReader
                  null,   // JsonWriter
                  null,   // JsonReaderListener
                  null,   // JsonWriterListener
                  null,   // JsonReader (second)
                  null,   // JsonWriter (second)
                  null,   // JsonReader (third)
                  null,   // JsonWriter (third)
                  null,   // JsonReader (fourth)
                  null);  // JsonWriter (fourth)
        }

        // -----------------------------------------------------------------
        // Abstract methods from JsonValue – they are not needed for this test,
        // so we provide trivial implementations.
        // -----------------------------------------------------------------
        @Override
        public Object getValue() {
            return null;
        }

        @Override
        public void setValue(Object value) {
            // no‑op
        }
    }

    @Test
    public void testSetType() throws Exception {
        // Arrange – create a JsonValue instance (value can be anything, here we use an empty list)
        List<String> original = new ArrayList<>();
        JsonValue jsonValue = new TestJsonValue(original);

        // Use reflection to obtain the private 'type' field inside JsonValue
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Act – set the type to List.class
        Type listType = List.class;
        jsonValue.setType(listType);

        // Assert – the internal 'type' field must now hold List.class
        assertEquals("JsonValue.type should be set to the supplied type",
                     listType, typeField.get(jsonValue));

        // Act – set the type to a different type (ArrayList.class)
        Type arrayListType = ArrayList.class;
        jsonValue.setType(arrayListType);

        // Assert – the internal field must reflect the new type
        assertEquals("JsonValue.type should be updated when a new type is supplied",
                     arrayListType, typeField.get(jsonValue));

        // Act – set the type back to null
        jsonValue.setType(null);

        // Assert – the internal field should now be null
        assertNull("JsonValue.type should be null after setting a null type",
                   typeField.get(jsonValue));
    }
}
