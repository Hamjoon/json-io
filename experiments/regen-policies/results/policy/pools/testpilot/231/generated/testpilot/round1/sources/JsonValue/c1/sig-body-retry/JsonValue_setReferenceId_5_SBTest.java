package com.cedarsoftware.io;

import org.junit.Test;
import java.io.IOException;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * required for testing the {@code setReferenceId} method.
     */
    private static class TestJsonValue extends JsonValue {
        public TestJsonValue() {
            super();
        }

        @Override
        public void writeJson(JsonWriter writer) throws IOException {
            // No‑op – not needed for this test
        }

        @Override
        public void readJson(JsonReader reader) throws IOException {
            // No‑op – not needed for this test
        }
    }

    @Test
    public void testSetReferenceId() throws Exception {
        // Create a concrete instance of JsonValue
        JsonValue jsonValue = new TestJsonValue();

        // Access the private fields that setReferenceId manipulates
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);

        // ---- First scenario: set a non‑null reference id ----
        Long firstId = 42L;
        jsonValue.setReferenceId(firstId);

        assertEquals("refId should be set to the supplied value", firstId, refIdField.get(jsonValue));
        assertTrue("isFinished should be true after setting a reference id",
                (Boolean) isFinishedField.get(jsonValue));

        // ---- Second scenario: set a null reference id ----
        jsonValue.setReferenceId(null);

        assertNull("refId should be null when a null id is supplied", refIdField.get(jsonValue));
        assertTrue("isFinished should remain true even when a null id is supplied",
                (Boolean) isFinishedField.get(jsonValue));
    }
}
