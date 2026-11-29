package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getTarget()} method.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() throws Exception {
        // Arrange – create a distinct object to be used as the target
        Object expectedTarget = new Object();

        JsonValue jsonValue;

        // Try to use a constructor that accepts the target directly.
        // If such a constructor does not exist, fall back to the default
        // constructor and inject the target via reflection.
        try {
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class);
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance(expectedTarget);
        } catch (NoSuchMethodException e) {
            // No (Object) constructor – use the no‑arg constructor and set the private field.
            Constructor<JsonValue> defaultCtor = JsonValue.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            jsonValue = defaultCtor.newInstance();

            Field targetField = JsonValue.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(jsonValue, expectedTarget);
        }

        // Act – retrieve the target via the public getter
        Object actualTarget = jsonValue.getTarget();

        // Assert – the returned object must be the same instance that was set
        assertSame("JsonValue#getTarget() should return the exact object that was stored as target",
                expectedTarget, actualTarget);
    }
}
