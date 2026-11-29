package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that {@link JsonValue#setFinished()} correctly flips the internal {@code isFinished}
 * flag from {@code false} to {@code true}.  Because {@code JsonValue} is abstract we
 * provide a minimal concrete subclass that implements the required abstract method.
 */
public class JsonValue_setFinished_7_SBTest {

    /** Minimal concrete implementation of {@link JsonValue} for testing purposes. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public void writeValue(JsonWriter writer) {
            // No‑op implementation – the test does not need actual JSON output.
        }
    }

    @Test
    public void testSetFinished() throws Exception {
        // Arrange: create a concrete JsonValue instance
        JsonValue jsonValue = new TestJsonValue();

        // Use reflection to access the private 'isFinished' field
        java.lang.reflect.Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Assert the initial state is false (or default)
        assertFalse("isFinished should be false before setFinished()", (Boolean) finishedField.get(jsonValue));

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert the state has changed to true
        assertTrue("isFinished should be true after setFinished()", (Boolean) finishedField.get(jsonValue));
    }
}
