package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setFinishedTarget(Object, boolean)}.
 */
public class JsonValue_setFinishedTarget_9_STest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange: create a JsonValue with an arbitrary target (the target is not used by setFinishedTarget)
        JsonValue jsonValue = new JsonValue(new Object());

        // Use reflection to obtain the private fields we need to inspect
        Field finishedTargetField = JsonValue.class.getDeclaredField("finishedTarget");
        finishedTargetField.setAccessible(true);
        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);

        // Pre‑condition: both fields should be null / false
        assertNull("finishedTarget should start as null", finishedTargetField.get(jsonValue));
        assertFalse("isFinished should start as false", isFinishedField.getBoolean(jsonValue));

        // Act 1: set a first finished target
        Object firstTarget = new Object();
        Object returned1 = jsonValue.setFinishedTarget(firstTarget, true);

        // Assert 1: the method should return the previous value (null) and update the fields
        assertNull("First call should return previous finishedTarget (null)", returned1);
        assertSame("finishedTarget should be set to firstTarget", firstTarget, finishedTargetField.get(jsonValue));
        assertTrue("isFinished should be true after first call", isFinishedField.getBoolean(jsonValue));

        // Act 2: set a second finished target, changing the flag to false
        Object secondTarget = new Object();
        Object returned2 = jsonValue.setFinishedTarget(secondTarget, false);

        // Assert 2: the method should return the previous finishedTarget (firstTarget) and update fields again
        assertSame("Second call should return previous finishedTarget (firstTarget)", firstTarget, returned2);
        assertSame("finishedTarget should now be secondTarget", secondTarget, finishedTargetField.get(jsonValue));
        assertFalse("isFinished should be false after second call", isFinishedField.getBoolean(jsonValue));
    }
}
