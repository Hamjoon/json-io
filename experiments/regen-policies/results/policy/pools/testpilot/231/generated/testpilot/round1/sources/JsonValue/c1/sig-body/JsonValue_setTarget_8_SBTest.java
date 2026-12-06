package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_setTarget_8_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // Arrange
        JsonValue jsonValue = new JsonValue();

        // Act – set a non‑null target
        String targetString = "hello world";
        Object returned = jsonValue.setTarget(targetString);

        // Assert – method returns the same object
        assertSame("setTarget should return the supplied object", targetString, returned);

        // Use reflection to verify the private 'target' field was updated
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object internalTarget = targetField.get(jsonValue);
        assertSame("Internal target field should match the supplied object", targetString, internalTarget);

        // Verify that the private 'type' field was set to the class of the supplied object
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        Object internalType = typeField.get(jsonValue);
        assertEquals("Internal type field should be set to the class of the supplied object",
                     String.class, internalType);

        // Act – set a null target
        Object returnedNull = jsonValue.setTarget(null);

        // Assert – method returns null
        assertNull("setTarget should return null when null is supplied", returnedNull);

        // Verify that the internal target is now null
        Object internalTargetAfterNull = targetField.get(jsonValue);
        assertNull("Internal target field should be null after setting null", internalTargetAfterNull);

        // Verify that the type field has NOT been changed (remains String.class)
        Object internalTypeAfterNull = typeField.get(jsonValue);
        assertEquals("Internal type field should remain unchanged when null is supplied",
                     String.class, internalTypeAfterNull);
    }
}
