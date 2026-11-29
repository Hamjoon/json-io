package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isFinished()} method.
 */
public class JsonValue_isFinished_6_SBTest {

    @Test
    public void testIsFinished() throws Exception {
        // Use a concrete subclass of JsonValue (JsonObject) for testing.
        JsonValue jsonValue = new JsonObject();

        // By default the internal flag should be false.
        assertFalse("Initially isFinished should be false", jsonValue.isFinished());

        // Use reflection to flip the private 'isFinished' field to true.
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonValue, true);

        // Verify that the getter now returns true.
        assertTrue("After setting via reflection, isFinished should be true", jsonValue.isFinished());

        // Set the flag back to false and verify again.
        finishedField.setBoolean(jsonValue, false);
        assertFalse("After resetting via reflection, isFinished should be false", jsonValue.isFinished());
    }
}
