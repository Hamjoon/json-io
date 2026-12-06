package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link JsonValue#getTarget()} / {@link JsonValue#setTarget(Object)}.
 *
 * The original test tried to instantiate {@code JsonValue} directly, but the class is
 * abstract in the current version of the library.  Using a Mockito mock with
 * {@code CALLS_REAL_METHODS} allows us to exercise the concrete {@code getTarget} /
 * {@code setTarget} implementations while letting Mockito provide dummy implementations
 * for any abstract members.
 */
public class JsonValue_getTarget_10_STest {

    @Test
    public void testGetTarget() {
        // Create a mock of the abstract JsonValue that calls real methods for concrete ones
        JsonValue jsonValue = mock(JsonValue.class, CALLS_REAL_METHODS);

        // Verify that the initial target is null
        assertNull("Initial target should be null", jsonValue.getTarget());

        // Prepare a sample target object
        String expectedTarget = "sampleTarget";

        // Set the target using the public setter
        jsonValue.setTarget(expectedTarget);

        // Retrieve the target and verify it is the same instance that was set
        Object actualTarget = jsonValue.getTarget();
        assertSame("The retrieved target should be the same object that was set",
                expectedTarget, actualTarget);
    }
}
