package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class JsonValue_setTarget_8_STest {

    @Test
    public void testSetTarget() {
        // Create a mock of the abstract JsonValue that calls real methods for concrete implementations
        JsonValue jv = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);

        // Initially the target should be null
        assertNull("Initial target must be null", jv.getTarget());

        // Set a first target object and verify the returned previous value is null
        Object firstTarget = new Object();
        Object previous1 = jv.setTarget(firstTarget);
        assertNull("First call should return null (no previous target)", previous1);
        assertSame("Target should now be the first object", firstTarget, jv.getTarget());

        // Set a second target object and verify the returned previous value is the first object
        Object secondTarget = new Object();
        Object previous2 = jv.setTarget(secondTarget);
        assertSame("Second call should return the first target object", firstTarget, previous2);
        assertSame("Target should now be the second object", secondTarget, jv.getTarget());

        // Reset the target to null and verify the returned previous value is the second object
        Object previous3 = jv.setTarget(null);
        assertSame("Resetting to null should return the second target object", secondTarget, previous3);
        assertNull("Target should now be null again", jv.getTarget());
    }
}
