package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getTarget()}.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() throws Exception {
        // Arrange – create a distinct target object
        String expectedTarget = "expected-value";

        JsonValue jsonValue;

        // JsonValue in json‑io has a constructor that accepts the target,
        // but older versions may only have a no‑arg constructor.
        // Try the (Object) constructor first; if it does not exist, fall back
        // to the default constructor and set the private field via reflection.
        try {
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class);
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance(expectedTarget);
        } catch (NoSuchMethodException nsme) {
            // No (Object) constructor – use the default constructor and inject the field.
            jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();
            Field targetField = JsonValue.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(jsonValue, expectedTarget);
        }

        // Act – retrieve the target via the public getter
        Object actualTarget = jsonValue.getTarget();

        // Assert – the returned object must be the exact same instance that was set
        assertSame("JsonValue#getTarget() should return the exact object supplied as target",
                expectedTarget, actualTarget);
    }
}
