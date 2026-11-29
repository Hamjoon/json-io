package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code setFinishedTarget(Object, boolean)} method of {@link JsonObject}.
 * The method should:
 *   1. Set the internal {@code target} to the supplied object.
 *   2. Set the internal {@code isFinished} flag to the supplied boolean.
 *   3. Return the supplied object.
 *
 * The test verifies all three behaviours using reflection to inspect the
 * private fields because the class does not expose public getters for them.
 */
public class JsonObject_setFinishedTarget_2_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange – create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // Act – first call with a non‑null target and isFinished = true
        String firstTarget = "first";
        Object returnedFirst = jsonObject.setFinishedTarget(firstTarget, true);

        // Assert – the method must return the same object that was passed in
        assertSame("Returned object should be the same as the supplied target", firstTarget, returnedFirst);

        // Verify the private 'target' field now holds the supplied object
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        assertSame("Internal target field should be set to the supplied object", firstTarget, targetField.get(jsonObject));

        // Verify the private 'isFinished' flag is true
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        assertTrue("Internal isFinished flag should be true after first call", (Boolean) finishedField.get(jsonObject));

        // Act – second call with a different target and isFinished = false
        Integer secondTarget = 42;
        Object returnedSecond = jsonObject.setFinishedTarget(secondTarget, false);

        // Assert – the method must return the new object
        assertSame("Returned object should be the new supplied target", secondTarget, returnedSecond);

        // Verify the private 'target' field now holds the new object
        assertSame("Internal target field should be updated to the new object", secondTarget, targetField.get(jsonObject));

        // Verify the private 'isFinished' flag is now false
        assertFalse("Internal isFinished flag should be false after second call", (Boolean) finishedField.get(jsonObject));
    }
}
