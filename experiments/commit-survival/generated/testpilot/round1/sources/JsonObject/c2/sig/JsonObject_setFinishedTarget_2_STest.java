package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonObject_setFinishedTarget_2_STest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // First invocation: setFinishedTarget with isFinished = true
        Object firstTarget = new Object();
        Object returnedFirst = jsonObject.setFinishedTarget(firstTarget, true);

        // Verify the method returns the same object that was passed in
        assertSame("Returned object should be the same as the supplied target", firstTarget, returnedFirst);

        // Use reflection to inspect the private fields of JsonObject
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Field finishedField = JsonObject.class.getDeclaredField("finished");
        finishedField.setAccessible(true);

        // Verify internal state after the first call
        assertSame("Internal target field should be set to the supplied object", firstTarget, targetField.get(jsonObject));
        assertTrue("Internal finished flag should be true after first call", (Boolean) finishedField.get(jsonObject));

        // Second invocation: setFinishedTarget with isFinished = false
        Object secondTarget = new Object();
        Object returnedSecond = jsonObject.setFinishedTarget(secondTarget, false);

        // Verify the method returns the new object
        assertSame("Returned object should be the same as the newly supplied target", secondTarget, returnedSecond);

        // Verify internal state after the second call
        assertSame("Internal target field should be updated to the new object", secondTarget, targetField.get(jsonObject));
        assertFalse("Internal finished flag should be false after second call", (Boolean) finishedField.get(jsonObject));
    }
}
