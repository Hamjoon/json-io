package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link JsonValue#getTarget()}.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() throws Exception {
        // Arrange – create a distinct target object
        String expectedTarget = "expected-value";

        // JsonValue in json‑io has a constructor that accepts the target.
        // Use reflection to obtain it (it may be non‑public in some versions).
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class);
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance(expectedTarget);

        // Act – retrieve the target via the public getter
        Object actualTarget = jsonValue.getTarget();

        // Assert – the returned object must be the exact same instance that was set
        assertSame(
                "JsonValue#getTarget() should return the exact object supplied as target",
                expectedTarget,
                actualTarget
        );
    }
}
