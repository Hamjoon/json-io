package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link JsonValue#getTarget()}.
 */
public class JsonValue_getTarget_10_SBTest {

    /**
     * Simple concrete implementation of the abstract {@link JsonValue}
     * that only provides the minimal behaviour required for the test.
     */
    private static final class SimpleJsonValue extends JsonValue {
        public SimpleJsonValue(Object target) {
            super(target);
        }

        @Override
        public Object getValue() {
            // For the purpose of this test the value is the same as the target.
            return target;
        }

        @Override
        public JsonReader getReader() {
            return jsonReader;
        }

        @Override
        public void setReader(JsonReader jsonReader) {
            this.jsonReader = jsonReader;
        }

        @Override
        public JsonWriter getWriter() {
            return jsonWriter;
        }

        @Override
        public void setWriter(JsonWriter jsonWriter) {
            this.jsonWriter = jsonWriter;
        }
    }

    @Test
    public void testGetTarget() {
        // ----- non‑null target -------------------------------------------------
        List<String> expected = new ArrayList<>();
        JsonValue jsonValue = new SimpleJsonValue(expected);

        // The method should return exactly the object supplied to the constructor.
        assertSame(
                "getTarget() should return the same instance that was passed to the constructor",
                expected,
                jsonValue.getTarget()
        );

        // ----- null target -----------------------------------------------------
        JsonValue jsonValueWithNull = new SimpleJsonValue(null);

        // When the target is null the getter must also return null.
        assertNull(
                "getTarget() should return null when the JsonValue was constructed with null",
                jsonValueWithNull.getTarget()
        );
    }
}
