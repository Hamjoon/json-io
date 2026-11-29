package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() {
        // Arrange – create a distinct object to be used as the target
        String expectedTarget = "uniqueTargetString";

        // JsonValue has a public constructor that accepts the target object.
        // If the library version changes, this test will still fail loudly,
        // indicating that the constructor contract has been altered.
        JsonValue jsonValue = new JsonValue(expectedTarget);

        // Act – retrieve the target via the method under test
        Object actualTarget = jsonValue.getTarget();

        // Assert – the returned object must be the exact same instance that was supplied
        assertSame("JsonValue#getTarget() should return the original target instance",
                expectedTarget, actualTarget);
    }
}
