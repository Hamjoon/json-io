package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Answers;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link JsonValue#setFinishedTarget(Object, boolean)}.
 *
 * The test verifies that the method returns the previous target value,
 * updates the internal target reference and correctly records the
 * finished flag.  Reflection is used to inspect the private fields
 * because JsonValue does not expose getters for them.
 */
public class JsonValue_setFinishedTarget_9_STest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange – create a JsonValue instance using a Mockito mock that calls real methods
        JsonValue jsonValue = mock(JsonValue.class, Answers.CALLS_REAL_METHODS);

        // Act – first call: set a target object and mark it as finished
        Object firstTarget = new Object();
        Object returnedFirst = jsonValue.setFinishedTarget(firstTarget, true);

        // Assert – the first call should return null (no previous target)
        assertNull("First call should return null because there was no previous target", returnedFirst);

        // Verify internal state after first call
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);
        assertSame("Internal target should be the object supplied in the first call", firstTarget, targetField.get(jsonValue));
        assertTrue("Finished flag should be true after the first call", finishedField.getBoolean(jsonValue));

        // Act – second call: replace the target and change the finished flag
        Object secondTarget = new Object();
        Object returnedSecond = jsonValue.setFinishedTarget(secondTarget, false);

        // Assert – the second call should return the first target object
        assertSame("Second call should return the previous target object", firstTarget, returnedSecond);

        // Verify internal state after second call
        assertSame("Internal target should now be the second object", secondTarget, targetField.get(jsonValue));
        assertFalse("Finished flag should now be false after the second call", finishedField.getBoolean(jsonValue));
    }
}
