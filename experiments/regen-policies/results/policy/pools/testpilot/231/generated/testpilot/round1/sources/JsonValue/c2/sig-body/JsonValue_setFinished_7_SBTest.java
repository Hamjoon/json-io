package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@code setFinished()} method of {@link JsonValue}.
 * The test creates a {@code JsonValue} instance, invokes {@code setFinished()},
 * and then verifies that the internal {@code isFinished} flag is set to {@code true}.
 * The verification is performed via the public {@code isFinished()} accessor if it exists,
 * otherwise via reflection on the private field.
 */
public class JsonValue_setFinished_7_SBTest {

    @Test
    public void testSetFinished() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a JsonValue instance.
        // --------------------------------------------------------------------
        JsonValue jsonValue;
        try {
            // Prefer a public no‑arg constructor if available.
            jsonValue = new JsonValue();
        } catch (Throwable t) {
            // Fallback: use reflection to invoke any no‑arg constructor.
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            jsonValue = ctor.newInstance();
        }

        // --------------------------------------------------------------------
        // 2. Call the method under test.
        // --------------------------------------------------------------------
        jsonValue.setFinished();

        // --------------------------------------------------------------------
        // 3. Verify that the internal flag is now true.
        // --------------------------------------------------------------------
        boolean finishedFlag;

        // Try the public accessor first (if it exists).
        try {
            Method isFinishedMethod = JsonValue.class.getMethod("isFinished");
            finishedFlag = (boolean) isFinishedMethod.invoke(jsonValue);
        } catch (NoSuchMethodException e) {
            // No public accessor – read the private field directly.
            Field finishedField = JsonValue.class.getDeclaredField("isFinished");
            finishedField.setAccessible(true);
            finishedFlag = finishedField.getBoolean(jsonValue);
        }

        assertTrue("JsonValue should be marked as finished after setFinished()", finishedFlag);
    }
}
