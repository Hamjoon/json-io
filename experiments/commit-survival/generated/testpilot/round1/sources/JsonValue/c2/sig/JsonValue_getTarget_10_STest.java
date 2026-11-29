package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class JsonValue_getTarget_10_STest {

    @Test
    public void testGetTarget() throws Exception {
        // Create a JsonValue instance
        JsonValue jsonValue = new JsonValue();

        // Initially the target should be null
        assertNull("Initial target should be null", jsonValue.getTarget());

        // Prepare a sample target object
        String expectedTarget = "sampleTarget";

        // Use reflection to set the private 'target' field (covers cases where no public setter exists)
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonValue, expectedTarget);

        // Verify that getTarget returns the object we set
        assertSame("getTarget should return the object that was set", expectedTarget, jsonValue.getTarget());
    }
}
