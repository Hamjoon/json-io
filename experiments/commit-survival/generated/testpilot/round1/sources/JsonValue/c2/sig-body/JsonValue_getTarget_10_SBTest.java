package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonValue#getTarget()} method.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() throws Exception {
        // Create an instance of JsonValue using the no‑arg constructor (may be private)
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance();

        // Prepare a distinct object to be used as the target
        Object expectedTarget = new Object();

        // Inject the expected target into the private 'target' field
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonValue, expectedTarget);

        // Verify that getTarget() returns the object we injected
        assertThat(jsonValue.getTarget(), is(expectedTarget));
    }
}
