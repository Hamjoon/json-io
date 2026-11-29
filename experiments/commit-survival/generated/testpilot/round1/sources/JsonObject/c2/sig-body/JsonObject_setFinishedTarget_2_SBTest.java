package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonObject_setFinishedTarget_2_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange
        JsonObject jsonObject = new JsonObject();
        String expectedTarget = "myTarget";

        // Act
        Object returned = jsonObject.setFinishedTarget(expectedTarget, true);

        // Assert that the method returns the same object that was passed in
        assertSame("Returned object should be the same as the supplied target", expectedTarget, returned);

        // Use reflection to verify the private 'target' field was set correctly
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object actualTarget = targetField.get(jsonObject);
        assertSame("Internal 'target' field should be set to the supplied object", expectedTarget, actualTarget);

        // Use reflection to verify the private 'isFinished' flag was set correctly
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        boolean isFinished = (Boolean) finishedField.get(jsonObject);
        assertTrue("Internal 'isFinished' flag should be true after call", isFinished);
    }
}
