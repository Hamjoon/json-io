package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link JsonValue#setFinishedTarget(Object, boolean)} method.
 * <p>
 * The original test failed because {@code JsonValue} is abstract in the
 * current version of the library and cannot be instantiated directly.
 * To exercise the concrete behaviour we provide a minimal concrete subclass
 * that implements the required abstract accessor methods.
 * </p>
 */
public class JsonValue_setFinishedTarget_9_STest {

    /**
     * Minimal concrete implementation of {@link JsonValue} used only for testing.
     */
    private static class TestJsonValue extends JsonValue {
        private Object target;
        private boolean finished;

        @Override
        public Object getTarget() {
            return target;
        }

        @Override
        public void setTarget(Object target) {
            this.target = target;
        }

        @Override
        public boolean isFinished() {
            return finished;
        }

        @Override
        public void setFinished(boolean finished) {
            this.finished = finished;
        }
    }

    @Test
    public void testSetFinishedTarget() {
        // Create a fresh JsonValue instance (concrete subclass)
        JsonValue jsonValue = new TestJsonValue();

        // Verify the initial state (no target, not finished)
        assertNull("Initial target should be null", jsonValue.getTarget());
        assertFalse("Initial finished flag should be false", jsonValue.isFinished());

        // First call: set a non‑null target and mark as finished
        Object firstTarget = new Object();
        Object returnedFirst = jsonValue.setFinishedTarget(firstTarget, true);

        // The method should return the previous target (null at this point)
        assertNull("First call should return previous target null", returnedFirst);
        // The internal state must reflect the new target and finished flag
        assertSame("Target should be the first object set", firstTarget, jsonValue.getTarget());
        assertTrue("Finished flag should be true after first call", jsonValue.isFinished());

        // Second call: replace the target and clear the finished flag
        Object secondTarget = new Object();
        Object returnedSecond = jsonValue.setFinishedTarget(secondTarget, false);

        // The method should return the previous target (the first object)
        assertSame("Second call should return the previous target (first object)", firstTarget, returnedSecond);
        // Verify that the internal state has been updated to the second target and flag cleared
        assertSame("Target should now be the second object set", secondTarget, jsonValue.getTarget());
        assertFalse("Finished flag should be false after second call", jsonValue.isFinished());

        // Third call: set target to null while keeping the finished flag true
        Object returnedThird = jsonValue.setFinishedTarget(null, true);
        assertSame("Third call should return the previous target (second object)", secondTarget, returnedThird);
        assertNull("Target should now be null", jsonValue.getTarget());
        assertTrue("Finished flag should be true after third call", jsonValue.isFinished());
    }
}
