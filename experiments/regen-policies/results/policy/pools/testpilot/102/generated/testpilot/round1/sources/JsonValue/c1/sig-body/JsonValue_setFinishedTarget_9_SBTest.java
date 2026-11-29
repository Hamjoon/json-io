package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setFinishedTarget_9_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange: create a JsonValue instance and set an initial target via reflection
        JsonValue jsonValue = new JsonValue();

        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonValue, "oldTarget");

        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(jsonValue, false);

        // Act: call setFinishedTarget with a new target and a true flag
        Object returned = jsonValue.setFinishedTarget("newTarget", true);

        // Assert: the method should return the previous target
        assertEquals("oldTarget", returned);

        // The internal target should now be the new value
        assertEquals("newTarget", targetField.get(jsonValue));

        // The isFinished flag should be updated to true
        assertTrue((Boolean) finishedField.get(jsonValue));
    }
}
