package com.cedarsoftware.io;

import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class JsonValue_setFinished_7_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * used only for exercising the {@code setFinished} behaviour.
     */
    private static class TestJsonValue extends JsonValue {
        private final Object payload;

        TestJsonValue(Object payload) {
            super(payload);
            this.payload = payload;
        }

        /**
         * The abstract {@code write} method required by {@link JsonValue}.
         * For the purpose of this test it does nothing.
         */
        @Override
        public void write(JsonWriter writer) throws IOException {
            // No‑op – we only need a concrete class to instantiate.
        }

        /**
         * Exposes the payload that was supplied to the constructor so the test
         * can verify that {@code setFinished} does not modify it.
         */
        Object getPayload() {
            return payload;
        }
    }

    @Test
    public void testSetFinished() {
        // Arrange: create a concrete JsonValue with an initial payload
        JsonValue jsonValue = new TestJsonValue("payload");

        // Pre‑condition: the JsonValue should not be marked as finished
        assertFalse("Initially finished flag must be false", jsonValue.isFinished());

        // Act: invoke setFinished()
        jsonValue.setFinished();

        // Assert: the finished flag is now true
        assertTrue("Finished flag should be true after setFinished()", jsonValue.isFinished());

        // Verify that calling setFinished() again does not change the state
        jsonValue.setFinished();
        assertTrue("Finished flag should remain true after subsequent setFinished()", jsonValue.isFinished());

        // Ensure that setFinished() does not alter the stored value
        assertEquals("The stored value must remain unchanged",
                "payload",
                ((TestJsonValue) jsonValue).getPayload());
    }
}
