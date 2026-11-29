package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setFinishedTarget_9_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * The library only requires the {@code readValue()} method to be implemented for
     * instantiation; the body can safely return {@code null} because the test never
     * invokes it.
     */
    private static final class TestJsonValue extends JsonValue {
        TestJsonValue(Object target, JsonReader reader) {
            super(target, reader);
        }

        @Override
        public Object readValue() {
            // No actual reading is required for this test.
            return null;
        }
    }

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Create a JsonValue instance – the constructor used by the library accepts a target and a reader.
        // Passing null for both is sufficient for this unit‑test because we only exercise setFinishedTarget.
        JsonValue jsonValue = new TestJsonValue(null, null);

        // Use reflection to obtain the private fields that setFinishedTarget manipulates.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Field finishedField = JsonValue.class.getDeclaredField("finished");
        finishedField.setAccessible(true);

        // Initially both fields should be null / false.
        assertNull("Initial target must be null", targetField.get(jsonValue));
        assertFalse("Initial finished flag must be false", finishedField.getBoolean(jsonValue));

        // First call – set a new target and mark it finished.
        Object firstTarget = new Object();
        Object returned1 = jsonValue.setFinishedTarget(firstTarget, true);

        // The method should return the previous target (null) and update the internal state.
        assertNull("First call should return the previous (null) target", returned1);
        assertSame("Target should now be the first object", firstTarget, targetField.get(jsonValue));
        assertTrue("Finished flag should now be true", finishedField.getBoolean(jsonValue));

        // Second call – replace the target with another object and change the finished flag.
        Object secondTarget = new Object();
        Object returned2 = jsonValue.setFinishedTarget(secondTarget, false);

        // The method should return the previous target (firstTarget) and update the fields again.
        assertSame("Second call should return the previous (first) target", firstTarget, returned2);
        assertSame("Target should now be the second object", secondTarget, targetField.get(jsonValue));
        assertFalse("Finished flag should now be false", finishedField.getBoolean(jsonValue));
    }
}
