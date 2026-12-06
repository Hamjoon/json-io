package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#isFinished()}.
 */
public class JsonValue_isFinished_6_SBTest {

    @Test
    public void testIsFinished() throws Exception {
        // JsonValue is abstract, so we use a concrete subclass (JsonObject) for testing.
        JsonObject jsonValue = new JsonObject();

        // By default the internal flag should be false.
        assertFalse("isFinished() should be false for a newly‑created instance",
                jsonValue.isFinished());

        // Use reflection to flip the private 'isFinished' field to true.
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonValue, true);

        // Verify that the accessor now reports true.
        assertTrue("isFinished() should reflect the updated field value",
                jsonValue.isFinished());

        // Reset the flag back to false and verify again.
        finishedField.setBoolean(jsonValue, false);
        assertFalse("isFinished() should reflect the reset field value",
                jsonValue.isFinished());
    }
}
