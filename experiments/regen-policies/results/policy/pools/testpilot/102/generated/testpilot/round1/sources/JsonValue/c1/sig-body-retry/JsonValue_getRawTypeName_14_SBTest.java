package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.io.IOException;

/**
 * Test for {@link JsonValue#getRawTypeName()}.
 * <p>
 * {@code JsonValue} is abstract, so we provide a minimal concrete subclass
 * that implements the abstract methods with no‑op bodies. This allows us to
 * instantiate the class and exercise the {@code getRawTypeName()} logic.
 */
public class JsonValue_getRawTypeName_14_SBTest {

    /** Minimal concrete implementation of the abstract {@link JsonValue}. */
    private static class TestJsonValue extends JsonValue {
        public TestJsonValue() {
            super();
        }

        @Override
        public void writeJson(JsonWriter writer, Object value) throws IOException {
            // No‑op implementation for testing purposes.
        }

        @Override
        public Object readJson(JsonReader reader) throws IOException {
            // No‑op implementation for testing purposes.
            return null;
        }
    }

    @Test
    public void testGetRawTypeName() throws Exception {
        // Use the concrete subclass so we can instantiate the abstract type.
        JsonValue jsonValue = new TestJsonValue();

        // Access the private 'type' field via reflection.
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // 1. When 'type' is non‑null, getRawTypeName() should return the raw class name.
        typeField.set(jsonValue, String.class);
        assertEquals("java.lang.String", jsonValue.getRawTypeName());

        // 2. When 'type' is null, getRawTypeName() should return null.
        typeField.set(jsonValue, null);
        assertNull(jsonValue.getRawTypeName());
    }
}
