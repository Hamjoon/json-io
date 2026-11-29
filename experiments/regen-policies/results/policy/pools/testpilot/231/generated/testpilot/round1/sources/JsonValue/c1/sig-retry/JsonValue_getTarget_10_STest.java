package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getTarget_10_STest {

    @Test
    public void testGetTarget() {
        // Create a concrete instance of the abstract JsonValue using an anonymous subclass
        JsonValue jsonValue = new JsonValue() {};

        // Verify that the initial target is null
        assertNull("Initial target should be null", jsonValue.getTarget());

        // Prepare a sample target object
        String expectedTarget = "sampleTarget";

        // Set the target using the public setter
        jsonValue.setTarget(expectedTarget);

        // Retrieve the target and verify it matches the one we set
        Object actualTarget = jsonValue.getTarget();
        assertSame("The target returned by getTarget() should be the same instance that was set",
                expectedTarget, actualTarget);
    }
}
