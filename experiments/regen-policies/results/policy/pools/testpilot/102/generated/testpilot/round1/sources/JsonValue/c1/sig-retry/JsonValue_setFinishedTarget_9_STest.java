package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setFinishedTarget(Object, boolean)}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The method returns the previous {@code finishedTarget} value.</li>
 *   <li>The internal {@code finishedTarget} field is updated to the supplied object.</li>
 *   <li>The internal flag that records whether the target is finished is updated to the supplied boolean.</li>
 * </ul>
 */
public class JsonValue_setFinishedTarget_9_STest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange: create a concrete JsonValue instance (JsonObject is a concrete subclass).
        JsonValue jsonValue = new JsonObject();

        // Use reflection to obtain the private fields we want to inspect.
        Field finishedTargetField = JsonValue.class.getDeclaredField("finishedTarget");
        finishedTargetField.setAccessible(true);
        Field finishedFlagField = JsonValue.class.getDeclaredField("finishedTargetSet");
        finishedFlagField.setAccessible(true);

        // Initially both fields should be null / false.
        assertNull("finishedTarget should start as null", finishedTargetField.get(jsonValue));
        assertFalse("finishedTargetSet should start as false", finishedFlagField.getBoolean(jsonValue));

        // Act: set a first finished target.
        Object firstTarget = new Object();
        Object returned1 = jsonValue.setFinishedTarget(firstTarget, true);

        // Assert: the method should return the previous value (null) and update the fields.
        assertNull("First call should return the previous finishedTarget (null)", returned1);
        assertSame("finishedTarget should now be the firstTarget object", firstTarget, finishedTargetField.get(jsonValue));
        assertTrue("finishedTargetSet flag should now be true", finishedFlagField.getBoolean(jsonValue));

        // Act: set a second finished target, this time with the flag false.
        Object secondTarget = new Object();
        Object returned2 = jsonValue.setFinishedTarget(secondTarget, false);

        // Assert: the method should return the previous target (firstTarget) and update the fields.
        assertSame("Second call should return the previous finishedTarget (firstTarget)", firstTarget, returned2);
        assertSame("finishedTarget should now be the secondTarget object", secondTarget, finishedTargetField.get(jsonValue));
        assertFalse("finishedTargetSet flag should now be false", finishedFlagField.getBoolean(jsonValue));
    }
}
