package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#setFinishedTarget(Object, boolean)}.
 *
 * The test verifies that the method returns the previous finished target,
 * updates the internal {@code finishedTarget} field and the {@code finished}
 * flag correctly.
 *
 * This version creates a concrete subclass of {@link JsonValue} because the
 * base class is abstract in the version of the library used for the tests.
 */
public class JsonValue_setFinishedTarget_9_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * class.  Only the abstract members that exist in the library are
     * implemented with no‑op behaviour sufficient for the test.
     */
    private static class TestJsonValue extends JsonValue {
        private Object value;

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }

        @Override
        public Class<?> getType() {
            // The concrete type is irrelevant for this test.
            return Object.class;
        }
    }

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange: create a fresh JsonValue instance.
        JsonValue jsonValue = new TestJsonValue();

        // Use reflection to obtain the private fields we want to inspect.
        Field finishedTargetField = JsonValue.class.getDeclaredField("finishedTarget");
        finishedTargetField.setAccessible(true);
        Field finishedFlagField = JsonValue.class.getDeclaredField("finished");
        finishedFlagField.setAccessible(true);

        // Initially both fields should be null / false.
        assertNull("finishedTarget should start as null", finishedTargetField.get(jsonValue));
        assertFalse("finished flag should start as false", finishedFlagField.getBoolean(jsonValue));

        // Act 1: set a first finished target.
        Object firstTarget = new Object();
        Object returned1 = jsonValue.setFinishedTarget(firstTarget, true);

        // Assert 1: the method should return the previous (null) target.
        assertNull("First call should return null as there was no previous finished target", returned1);
        // The internal state must now reflect the new values.
        assertSame("finishedTarget should be set to firstTarget", firstTarget, finishedTargetField.get(jsonValue));
        assertTrue("finished flag should be true after first call", finishedFlagField.getBoolean(jsonValue));

        // Act 2: replace the finished target with a second one and mark as not finished.
        Object secondTarget = new Object();
        Object returned2 = jsonValue.setFinishedTarget(secondTarget, false);

        // Assert 2: the method should return the previous target (firstTarget).
        assertSame("Second call should return the previous finished target (firstTarget)", firstTarget, returned2);
        // Verify the internal fields have been updated.
        assertSame("finishedTarget should now be secondTarget", secondTarget, finishedTargetField.get(jsonValue));
        assertFalse("finished flag should now be false", finishedFlagField.getBoolean(jsonValue));
    }
}
