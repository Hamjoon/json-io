package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#setTarget(Object)}.
 * <p>
 * The original test attempted to instantiate {@code JsonValue} directly, but the class is abstract.
 * This version creates an anonymous concrete subclass that provides minimal implementations for the
 * abstract methods, allowing the {@code setTarget} behaviour to be exercised.
 */
public class JsonValue_setTarget_8_STest {

    @Test
    public void testSetTarget() {
        // Create a concrete JsonValue instance via an anonymous subclass.
        JsonValue jsonValue = new JsonValue(null) {
            @Override
            public Object getValue() {
                // Not needed for this test – return a dummy value.
                return null;
            }

            @Override
            public JsonValueType getValueType() {
                // Not needed for this test – return a dummy value.
                return null;
            }
        };

        // Verify the initial target is null.
        assertNull("Initial target should be null", jsonValue.getTarget());

        // Set a new non‑null target and verify it is stored correctly.
        String newTarget = "newTargetObject";
        jsonValue.setTarget(newTarget);
        assertSame("The target should be the object that was set", newTarget, jsonValue.getTarget());

        // Change the target to a different object and verify the update.
        Integer anotherTarget = 42;
        jsonValue.setTarget(anotherTarget);
        assertSame("The target should be updated to the new object", anotherTarget, jsonValue.getTarget());

        // Finally, set the target to null and verify that the getter returns null.
        jsonValue.setTarget(null);
        assertNull("The target should be null after setting null", jsonValue.getTarget());
    }
}
