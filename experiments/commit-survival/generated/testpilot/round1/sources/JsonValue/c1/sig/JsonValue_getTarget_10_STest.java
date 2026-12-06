package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getTarget()}.
 */
public class JsonValue_getTarget_10_STest {

    @Test
    public void testGetTarget() throws Exception {
        // Create a JsonValue instance with a simple payload.
        JsonValue jsonValue = new JsonValue("payload", String.class, false);

        // Initially the target should be null.
        assertNull("Target should be null before it is set", jsonValue.getTarget());

        // Prepare a distinct object to be used as the target.
        Integer expectedTarget = Integer.valueOf(42);

        // Use reflection to set the private 'target' field (no public setter exists).
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonValue, expectedTarget);

        // Verify that getTarget() now returns the object we injected.
        Object actualTarget = jsonValue.getTarget();
        assertNotNull("Target should not be null after being set via reflection", actualTarget);
        assertEquals("Target returned by getTarget() does not match the expected value",
                     expectedTarget, actualTarget);
    }
}
