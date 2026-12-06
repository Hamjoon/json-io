package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonValue#getTarget()} method.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() throws Exception {
        // Prepare a distinct object to be used as the target
        Object expectedTarget = new Object();

        // JsonValue does not have a public no‑arg constructor.
        // Use the (Object target, String name, Object value) constructor instead.
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class, String.class, Object.class);
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance(expectedTarget, null, null);

        // Verify that getTarget() returns the object we supplied to the constructor
        assertThat(jsonValue.getTarget(), is(expectedTarget));
    }
}
