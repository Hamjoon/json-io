package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonObject_setFinishedTarget_2_STest {

    @Test
    public void testSetFinishedTarget() {
        // Create a fresh JsonObject instance
        JsonObject jsonObject = new JsonObject();

        // First invocation: setFinishedTarget with isFinished = true
        Object firstTarget = new Object();
        Object returnedFirst = jsonObject.setFinishedTarget(firstTarget, true);

        // Verify the method returns the same object that was passed in
        assertSame("Returned object should be the same as the supplied target",
                firstTarget, returnedFirst);

        // Verify internal state after the first call via public accessors
        assertSame("Internal target field should be set to the supplied object",
                firstTarget, jsonObject.getTarget());
        assertTrue("Internal finished flag should be true after first call",
                jsonObject.isFinished());

        // Second invocation: setFinishedTarget with isFinished = false
        Object secondTarget = new Object();
        Object returnedSecond = jsonObject.setFinishedTarget(secondTarget, false);

        // Verify the method returns the new object
        assertSame("Returned object should be the same as the newly supplied target",
                secondTarget, returnedSecond);

        // Verify internal state after the second call via public accessors
        assertSame("Internal target field should be updated to the new object",
                secondTarget, jsonObject.getTarget());
        assertFalse("Internal finished flag should be false after second call",
                jsonObject.isFinished());
    }
}
