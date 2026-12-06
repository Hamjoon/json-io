package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class JsonValue_setFinished_7_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract {@code write} method is implemented as a no‑op.
     */
    private static class ConcreteJsonValue extends JsonValue {
        public ConcreteJsonValue(Object value) {
            super(value);
        }

        @Override
        public void write(JsonWriter writer) throws IOException {
            // No‑op – the test only needs the finished flag behaviour.
        }
    }

    @Test
    public void testSetFinished() {
        // Arrange: create a JsonValue with an initial value
        JsonValue jsonValue = new ConcreteJsonValue("initial");

        // Pre‑condition: the JsonValue should not be finished yet
        assertFalse("JsonValue should not be finished before setFinished()", jsonValue.isFinished());

        // Act: mark the JsonValue as finished
        jsonValue.setFinished();

        // Assert: the finished flag is now true
        assertTrue("JsonValue should be finished after setFinished()", jsonValue.isFinished());

        // Act again: call setFinished a second time (should be idempotent)
        jsonValue.setFinished();

        // Assert: the flag remains true and no exception is thrown
        assertTrue("JsonValue should remain finished after a second setFinished()", jsonValue.isFinished());
    }
}
