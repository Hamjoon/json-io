package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setTarget_8_STest {

    @Test
    public void testSetTarget() {
        // Create a JsonValue instance with an initial (null) target.
        JsonValue jsonValue = new JsonValue(null);

        // Verify the initial target is null.
        assertNull(jsonValue.getTarget());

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
