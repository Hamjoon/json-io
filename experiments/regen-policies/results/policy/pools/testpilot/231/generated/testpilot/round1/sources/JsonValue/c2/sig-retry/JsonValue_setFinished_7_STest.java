package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Test that verifies the {@code setFinished()} behaviour of {@link JsonValue}.
 * <p>
 * {@code JsonValue} is abstract, therefore a minimal concrete subclass is created
 * solely for the purpose of exercising the non‑abstract API.
 */
public class JsonValue_setFinished_7_STest {

    /** Simple concrete implementation of the abstract {@link JsonValue}. */
    private static class TestJsonValue extends JsonValue {
        TestJsonValue(Object payload) {
            super(payload);
        }

        @Override
        public void write(JsonWriter writer) throws IOException {
            // No‑op – the test does not need any actual writing logic.
        }
    }

    @Test
    public void testSetFinished() {
        // Arrange: create a JsonValue with an arbitrary payload
        JsonValue jsonValue = new TestJsonValue("payload");

        // Pre‑condition: the JsonValue should not be marked as finished yet
        assertFalse("JsonValue should initially be unfinished", jsonValue.isFinished());

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert: after calling setFinished the JsonValue must report finished
        assertTrue("JsonValue should be marked as finished after setFinished()", jsonValue.isFinished());

        // Additional sanity check: calling setFinished again must leave the state unchanged (still true)
        jsonValue.setFinished();
        assertTrue("JsonValue should remain finished after a second setFinished()", jsonValue.isFinished());
    }
}
