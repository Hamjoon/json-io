package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonValue#setTarget(Object)}.
 */
public class JsonValue_setTarget_8_STest {

    @Test
    public void testSetTarget() {
        // Create a JsonValue mock that calls real methods for concrete implementations.
        // This allows us to test the concrete setTarget/getTarget logic without needing a concrete subclass.
        JsonValue jsonValue = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);

        // 1. Set a concrete target and verify it is stored correctly
        Object realTarget = new Object();
        jsonValue.setTarget(realTarget);
        assertSame("The target should be the exact object that was set", realTarget, jsonValue.getTarget());

        // 2. Overwrite the target with null and verify the field is cleared
        jsonValue.setTarget(null);
        assertNull("The target should be null after setting null", jsonValue.getTarget());

        // 3. Use a Mockito mock as the target and verify identity via Hamcrest matcher
        Object mockTarget = Mockito.mock(Object.class);
        jsonValue.setTarget(mockTarget);
        assertThat("The target should be the mock instance that was set",
                jsonValue.getTarget(), Matchers.sameInstance(mockTarget));
    }
}
