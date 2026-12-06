package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#isFinished()}.
 */
public class JsonValue_isFinished_6_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * used only for the purpose of this test.
     */
    private static final class TestJsonValue extends JsonValue {
        TestJsonValue(Object value) {
            super(value);
        }

        @Override
        public void write(JsonWriter writer) {
            // No‑op – we only need a concrete instance to test the finished flag.
        }
    }

    @Test
    public void testIsFinished() throws Exception {
        // Create a JsonValue instance (the constructor takes the wrapped value)
        JsonValue jsonValue = new TestJsonValue(null);

        // By default the "finished" flag should be false
        assertFalse("Initially isFinished() should return false", jsonValue.isFinished());

        // Use reflection to set the private 'finished' field to true
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonValue, true);

        // Now isFinished() should return true
        assertTrue("After setting the flag, isFinished() should return true", jsonValue.isFinished());
    }
}
