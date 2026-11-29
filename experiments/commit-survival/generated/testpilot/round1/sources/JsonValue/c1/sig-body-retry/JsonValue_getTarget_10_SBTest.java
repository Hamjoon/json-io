package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonValue#getTarget()} method.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() {
        // Arrange – create a distinct target object
        String expectedTarget = "expected-value";

        // JsonValue is abstract, so we use a concrete subclass (JsonString) that
        // stores the supplied target. This allows us to exercise getTarget()
        // without needing to change the library code.
        JsonValue jsonValue = new JsonString(expectedTarget);

        // Act – retrieve the target via the method under test
        Object actualTarget = jsonValue.getTarget();

        // Assert – the returned object must be the exact same instance
        // that was supplied to the constructor.
        assertSame(
                "The target returned should be the same instance supplied to the constructor",
                expectedTarget, actualTarget);
        // Additionally verify equality for completeness.
        assertEquals(
                "The target returned should be equal to the supplied value",
                expectedTarget, actualTarget);
        // Using Hamcrest for a more expressive check.
        assertThat(
                "Hamcrest matcher should confirm the target value",
                actualTarget, Matchers.is(expectedTarget));
    }
}
