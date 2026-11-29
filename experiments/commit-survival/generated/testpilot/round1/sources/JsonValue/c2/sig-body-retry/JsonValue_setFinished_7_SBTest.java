package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.IOException;

/**
 * Test for {@link JsonValue#setFinished()}.
 */
public class JsonValue_setFinished_7_SBTest {

    /**
     * Minimal concrete subclass of {@link JsonValue} so that we can instantiate it.
     * The {@code write} method is not needed for this test, so it is implemented as a no‑op.
     */
    private static class TestJsonValue extends JsonValue {
        @Override
        public void write(JsonWriter writer, Object o, JsonWriterContext context) throws IOException {
            // no‑op – not relevant for the setFinished test
        }
    }

    @Test
    public void testSetFinished() throws Exception {
        // Arrange: create a concrete JsonValue instance
        JsonValue jsonValue = new TestJsonValue();

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert: the private field 'isFinished' should now be true
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        Object value = finishedField.get(jsonValue);
        assertTrue("JsonValue should be marked as finished after setFinished()",
                value instanceof Boolean && (Boolean) value);
    }
}
