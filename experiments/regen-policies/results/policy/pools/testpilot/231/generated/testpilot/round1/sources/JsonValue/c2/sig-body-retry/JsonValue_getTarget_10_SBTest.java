package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() {
        // Arrange – create a distinct object to be used as the target
        String expectedTarget = "uniqueTargetString";

        // JsonValue is abstract, so we create an anonymous concrete subclass that
        // provides a no‑op implementation of the abstract writeJson method.
        JsonValue jsonValue = new JsonValue(expectedTarget) {
            @Override
            public void writeJson(JsonWriter writer, Map<String, Object> refMap) {
                // No‑op for test purposes
            }
        };

        // Act – retrieve the target via the method under test
        Object actualTarget = jsonValue.getTarget();

        // Assert – the returned object must be the exact same instance that was supplied
        assertSame(
                "JsonValue#getTarget() should return the original target instance",
                expectedTarget,
                actualTarget
        );
    }
}
