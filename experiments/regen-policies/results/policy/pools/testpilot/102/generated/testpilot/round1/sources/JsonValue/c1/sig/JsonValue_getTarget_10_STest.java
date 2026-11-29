package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class JsonValue_getTarget_10_STest {

    @Test
    public void testGetTarget() throws Exception {
        // Create a fresh JsonValue instance
        JsonValue jsonValue = new JsonValue();

        // ---- Scenario 1: non‑null target ------------------------------------
        // Prepare a distinct object to be used as the target
        String expectedTarget = "expectedTarget";

        // JsonValue does not expose a public setter for the target, so we set it
        // via reflection. The field name in the current json‑io implementation is
        // "target". If the implementation changes, the test will fail, which is
        // appropriate because the contract of getTarget would have changed.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonValue, expectedTarget);

        // Verify that getTarget returns the exact object we stored
        assertSame("getTarget should return the object that was set as the target",
                expectedTarget, jsonValue.getTarget());

        // ---- Scenario 2: null target ----------------------------------------
        // Reset the target to null
        targetField.set(jsonValue, null);

        // Verify that getTarget now returns null
        assertNull("getTarget should return null when the internal target is null",
                jsonValue.getTarget());
    }
}
