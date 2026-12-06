package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_setTarget_8_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract {@code copy()} method is implemented because it is
     * the only abstract method in the current library version.  All other
     * behaviour (including {@code setTarget}) is inherited from the
     * abstract base class.
     */
    private static class TestJsonValue extends JsonValue {
        @Override
        public JsonValue copy() {
            // For the purpose of this test a simple self‑reference is sufficient.
            return this;
        }
    }

    @Test
    public void testSetTarget() throws Exception {
        // Arrange – create a concrete instance of the abstract JsonValue
        JsonValue jsonValue = new TestJsonValue();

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
