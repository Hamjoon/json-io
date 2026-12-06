package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.IOException;

/**
 * Tests the {@link JsonValue#isFinished()} method.
 *
 * The {@code JsonValue} class does not expose a public setter for the
 * {@code isFinished} flag, so this test uses reflection to manipulate the
 * private field directly and verify that {@code isFinished()} returns the
 * expected value.
 *
 * Because {@code JsonValue} is abstract, we create an anonymous concrete
 * subclass that provides a no‑op implementation of the abstract {@code write}
 * method.
 */
public class JsonValue_isFinished_6_SBTest {

    @Test
    public void testIsFinished() throws Exception {
        // Create an instance of JsonValue using an anonymous concrete subclass.
        JsonValue jsonValue = new JsonValue() {
            @Override
            public void write(JsonWriter writer) throws IOException {
                // No‑op implementation – not needed for this test.
            }
        };

        // Obtain the private 'isFinished' field.
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // ---- Case 1: isFinished = true ----
        finishedField.setBoolean(jsonValue, true);
        assertTrue("isFinished() should return true when the internal flag is true",
                jsonValue.isFinished());

        // ---- Case 2: isFinished = false ----
        finishedField.setBoolean(jsonValue, false);
        assertFalse("isFinished() should return false when the internal flag is false",
                jsonValue.isFinished());
    }
}
