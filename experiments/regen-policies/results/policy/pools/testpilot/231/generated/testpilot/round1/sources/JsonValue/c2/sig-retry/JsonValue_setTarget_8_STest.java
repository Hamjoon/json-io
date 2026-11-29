package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setTarget(Object)}.
 *
 * The contract of {@code setTarget} in the json‑io library is to replace the
 * internal target object and return the previous target (or {@code null} if
 * none was set). This test verifies both the returned value and the internal
 * state change using reflection to access the private {@code target} field.
 */
public class JsonValue_setTarget_8_STest {

    @Test
    public void testSetTarget() throws Exception {
        // Use a concrete subclass of JsonValue – JsonObject has a public no‑arg ctor.
        JsonValue jsonValue = new JsonObject();

        // Access the private 'target' field via reflection.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);

        // Initially the target should be null.
        assertNull("Initial target should be null", targetField.get(jsonValue));

        // First set: replace null with an object.
        Object firstTarget = new Object();
        Object returnedFirst = jsonValue.setTarget(firstTarget);

        // The method should return the previous (null) target.
        assertNull("setTarget should return previous null target", returnedFirst);
        // The internal field must now hold the new object.
        assertSame("Internal target should be firstTarget after first set",
                firstTarget, targetField.get(jsonValue));

        // Second set: replace the existing object with a different one.
        String secondTarget = "second";
        Object returnedSecond = jsonValue.setTarget(secondTarget);

        // The method should return the previous (firstTarget) object.
        assertSame("setTarget should return the previous target (firstTarget)",
                firstTarget, returnedSecond);
        // The internal field must now hold the second object.
        assertSame("Internal target should be secondTarget after second set",
                secondTarget, targetField.get(jsonValue));

        // Third set: set back to null.
        Object returnedThird = jsonValue.setTarget(null);
        assertSame("setTarget should return the previous target (secondTarget)",
                secondTarget, returnedThird);
        assertNull("Internal target should be null after setting null",
                targetField.get(jsonValue));
    }
}
