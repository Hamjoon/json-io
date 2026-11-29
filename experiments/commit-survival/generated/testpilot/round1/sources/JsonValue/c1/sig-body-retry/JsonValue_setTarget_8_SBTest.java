package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setTarget(Object)}.
 *
 * The original test attempted to instantiate {@link JsonValue} directly, but
 * {@code JsonValue} is abstract.  The fix uses a concrete subclass
 * {@link JsonObject}, which inherits the {@code setTarget} implementation
 * and the private {@code target} and {@code javaType} fields we want to
 * verify.
 */
public class JsonValue_setTarget_8_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // Arrange: create a fresh JsonValue instance via a concrete subclass
        JsonValue jsonValue = new JsonObject();   // JsonObject is a concrete subclass of JsonValue

        // Use reflection to access the private fields that setTarget manipulates
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);

        // Act 1: set a non‑null target
        String expectedTarget = "hello world";
        jsonValue.setTarget(expectedTarget);

        // Assert 1: the internal target field is set correctly
        assertEquals("Target field should contain the object passed to setTarget",
                expectedTarget, targetField.get(jsonValue));

        // Assert 2: javaType is updated to the class of the target
        assertEquals("javaType should be set to the target's class",
                String.class, javaTypeField.get(jsonValue));

        // Act 2: set a null target
        jsonValue.setTarget(null);

        // Assert 3: the internal target field becomes null
        assertNull("Target field should be null after setting a null target",
                targetField.get(jsonValue));

        // Assert 4: javaType remains unchanged when target is null
        assertEquals("javaType should remain unchanged when target is null",
                String.class, javaTypeField.get(jsonValue));
    }
}
