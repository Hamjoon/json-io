package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getTarget_10_STest {

    @Test
    public void testGetTarget() {
        // Arrange: create a JsonValue with an initial value
        String originalValue = "original";
        JsonValue jsonValue = new JsonValue(originalValue);

        // Act & Assert: when no explicit target is set, getTarget() should return the original value
        assertEquals("When target is not set, getTarget() should return the original value",
                     originalValue, jsonValue.getTarget());

        // Act: set a new target object
        String newTarget = "newTarget";
        jsonValue.setTarget(newTarget);

        // Assert: getTarget() should now return the newly set target
        assertEquals("After setting a target, getTarget() should return that target",
                     newTarget, jsonValue.getTarget());

        // Act: reset the target to null
        jsonValue.setTarget(null);

        // Assert: getTarget() should fall back to the original value again
        assertEquals("When target is cleared, getTarget() should revert to the original value",
                     originalValue, jsonValue.getTarget());
    }
}
