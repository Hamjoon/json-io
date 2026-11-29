package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setTarget(Object)}.
 */
public class JsonValue_setTarget_8_STest {

    /**
     * Minimal concrete implementation of {@link JsonValue} required for testing.
     */
    private static class MinimalJsonValue extends JsonValue {
        MinimalJsonValue(Object target) {
            super(target);
        }

        @Override
        public JsonValue.JsonType getJsonType() {
            // Not relevant for this test
            return null;
        }

        @Override
        public Object getValue() {
            // Not relevant for this test
            return null;
        }
    }

    @Test
    public void testSetTarget() throws Exception {
        // Arrange – create a JsonValue instance.  The public constructor that accepts an
        // Object is available in json‑io; passing null creates an empty wrapper.
        JsonValue jsonValue = new MinimalJsonValue(null);

        // Use reflection to obtain the private 'target' field so we can verify its state.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);

        // Pre‑condition: the target should be null.
        assertNull("Initial target must be null", targetField.get(jsonValue));

        // Act – set a first target.
        Object firstTarget = new Object();
        Object returnedBeforeFirst = jsonValue.setTarget(firstTarget);

        // Assert – the method should return the previous target (null) and store the new one.
        assertNull("setTarget should return the previous target (null) on first call", returnedBeforeFirst);
        assertSame("Internal target must be the object we just set", firstTarget, targetField.get(jsonValue));

        // Act – set a second target.
        Object secondTarget = new Object();
        Object returnedBeforeSecond = jsonValue.setTarget(secondTarget);

        // Assert – the method should now return the first target and replace it with the second.
        assertSame("setTarget should return the previous target (firstTarget) on second call", firstTarget, returnedBeforeSecond);
        assertSame("Internal target must now be the second object", secondTarget, targetField.get(jsonValue));
    }
}
