package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setFinishedTarget_9_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange – create a concrete instance of the abstract JsonValue class
        JsonValue jsonValue = new JsonValue() {
            // No additional behaviour needed for this test
        };
        String targetObject = "sampleString";

        // Act – first call with isFinished = true
        Object returned = jsonValue.setFinishedTarget(targetObject, true);

        // Assert return value
        assertSame("Returned object should be the same as the supplied target", targetObject, returned);

        // Use reflection to verify internal state after first call
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object internalTarget = targetField.get(jsonValue);
        assertSame("Internal target field should be set to the supplied object", targetObject, internalTarget);

        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        Object internalJavaType = javaTypeField.get(jsonValue);
        assertEquals("javaType field should be the class of the supplied object",
                targetObject.getClass(), internalJavaType);

        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);
        Object internalIsFinished = isFinishedField.get(jsonValue);
        assertTrue("isFinished flag should be true after the call", (Boolean) internalIsFinished);

        // Act – second call with isFinished = false to ensure the flag toggles correctly
        returned = jsonValue.setFinishedTarget(targetObject, false);
        assertSame("Returned object should still be the same after second call", targetObject, returned);

        // Verify the flag is now false
        internalIsFinished = isFinishedField.get(jsonValue);
        assertFalse("isFinished flag should be false after the second call", (Boolean) internalIsFinished);
    }
}
