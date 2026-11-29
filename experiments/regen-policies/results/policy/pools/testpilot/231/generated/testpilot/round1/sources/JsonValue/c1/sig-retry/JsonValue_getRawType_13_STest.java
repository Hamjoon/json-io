package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link JsonValue#getRawType()}.
 */
public class JsonValue_getRawType_13_STest {

    /**
     * Minimal concrete subclass of {@link JsonValue} so that we can instantiate it in the test.
     * The only abstract method in {@code JsonValue} is {@code write(JsonWriter)}; we provide a no‑op
     * implementation because the test does not need any actual writing behaviour.
     */
    private static class TestJsonValue extends JsonValue {
        TestJsonValue(Object value, Type type) {
            super(value, type);
        }

        @Override
        public void write(JsonWriter writer) throws IOException {
            // No‑op – writing is irrelevant for the getRawType() tests.
        }
    }

    @Test
    public void testGetRawType() throws Exception {
        // ----- Simple (non‑parameterized) type -----
        JsonValue simple = new TestJsonValue("plain string", String.class);
        assertEquals("Raw type for a plain String should be String.class",
                     String.class, simple.getRawType());

        // ----- Parameterized type (e.g., List<String>) -----
        // Helper class to expose a generic field
        class Dummy {
            List<String> list;
        }
        Field listField = Dummy.class.getDeclaredField("list");
        Type genericListType = listField.getGenericType(); // java.util.List<java.lang.String>

        JsonValue param = new TestJsonValue(new ArrayList<>(), genericListType);
        assertEquals("Raw type for a parameterized List should be List.class",
                     List.class, param.getRawType());
    }
}
