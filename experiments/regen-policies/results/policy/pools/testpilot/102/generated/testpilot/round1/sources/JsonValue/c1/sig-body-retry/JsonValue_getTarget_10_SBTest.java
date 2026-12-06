package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#getTarget()} method.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() {
        // Arrange – create a distinct object to be used as the target
        Object expectedTarget = new Object();

        // JsonValue is abstract; use a concrete subclass (JsonObject) that forwards the target.
        JsonValue jsonValue = new JsonObject(expectedTarget);

        // Act – retrieve the target via the public getter
        Object actualTarget = jsonValue.getTarget();

        // Assert – the returned object must be the same instance that was set
        assertSame("JsonValue#getTarget() should return the exact object that was stored as target",
                expectedTarget, actualTarget);
    }
}
