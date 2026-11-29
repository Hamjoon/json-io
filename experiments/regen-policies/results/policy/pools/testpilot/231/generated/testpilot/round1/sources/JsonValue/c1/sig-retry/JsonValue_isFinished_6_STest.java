package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#isFinished()} and {@link JsonValue#setFinished()} behavior.
 * <p>
 * {@code JsonValue} is abstract, so we provide a minimal concrete subclass that
 * implements the required {@code write(JsonWriter)} method.  The subclass simply
 * forwards the payload to the protected {@code JsonValue} constructor.
 */
public class JsonValue_isFinished_6_STest {

    /** Minimal concrete implementation of {@link JsonValue} for testing purposes. */
    private static class TestJsonValue extends JsonValue {
        TestJsonValue(Object payload) {
            super(payload);
        }

        @Override
        public void write(JsonWriter writer) {
            // No‑op – we only need a concrete class to instantiate.
        }
    }

    @Test
    public void testIsFinished() {
        // Create a JsonValue instance with an arbitrary payload.
        JsonValue jsonValue = new TestJsonValue("sample payload");

        // By default a newly created JsonValue should not be marked as finished.
        assertFalse("New JsonValue should not be finished", jsonValue.isFinished());

        // Mark the JsonValue as finished and verify the state changes accordingly.
        jsonValue.setFinished();               // setFinished() takes no arguments
        assertTrue("JsonValue should be finished after setFinished()", jsonValue.isFinished());

        // Verify that a fresh instance again reports not‑finished.
        JsonValue fresh = new TestJsonValue("another payload");
        assertFalse("A new JsonValue should start as not finished", fresh.isFinished());
    }
}
