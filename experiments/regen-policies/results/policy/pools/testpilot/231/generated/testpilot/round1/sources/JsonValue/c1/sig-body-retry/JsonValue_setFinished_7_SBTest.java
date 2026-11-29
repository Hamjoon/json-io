package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#setFinished()} method.
 */
public class JsonValue_setFinished_7_SBTest {

    /**
     * Concrete implementation of the abstract {@link JsonValue} used only for testing.
     */
    private static class JsonValueImpl extends JsonValue {
        @Override
        public void write(JsonWriter writer) {
            // No‑op implementation – the test does not need any actual writing behaviour.
        }
    }

    @Test
    public void testSetFinished() throws Exception {
        // Arrange: create a concrete JsonValue instance
        JsonValue jsonValue = new JsonValueImpl();

        // Use reflection to access the private 'isFinished' field
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Pre‑condition: the flag should be false before calling setFinished()
        assertFalse("isFinished should be false before setFinished()", (boolean) finishedField.get(jsonValue));

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert: the flag must now be true
        assertTrue("isFinished should be true after setFinished()", (boolean) finishedField.get(jsonValue));
    }
}
