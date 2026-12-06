package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link JsonValue#getTarget()} and {@link JsonValue#setTarget(Object)}.
 *
 * <p>The original {@code JsonValue} class is abstract, therefore a minimal concrete
 * subclass is created inside the test to allow instantiation.</p>
 */
public class JsonValue_getTarget_10_STest {

    /**
     * Simple concrete implementation of the abstract {@code JsonValue} class.
     * Only the abstract methods are stubbed out because they are not needed for
     * the behaviour under test (target handling).
     */
    private static class ConcreteJsonValue extends JsonValue {
        ConcreteJsonValue(Object original) {
            super(original);
        }

        // The abstract contract of JsonValue requires these methods.
        // They are not used by the test, so a no‑op implementation is sufficient.
        @Override
        public Object getValue() {
            return null;
        }

        @Override
        public void setValue(Object value) {
            // no‑op
        }
    }

    @Test
    public void testGetTarget() {
        // Arrange: create a JsonValue with an initial value
        String originalValue = "original";
        JsonValue jsonValue = new ConcreteJsonValue(originalValue);

        // Act & Assert: when no explicit target is set, getTarget() should return the original value
        assertEquals("When target is not set, getTarget() should return the original value",
                     originalValue, jsonValue.getTarget());

        // Act: set a new target object
        String newTarget = "newTarget";
        jsonValue.setTarget(newTarget);

        // Assert: getTarget() should now return the newly set target
        assertEquals("After setting a target, getTarget() should return that target",
                     newTarget, jsonValue.getTarget());

        // Act: reset the target to null
        jsonValue.setTarget(null);

        // Assert: getTarget() should fall back to the original value again
        assertEquals("When target is cleared, getTarget() should revert to the original value",
                     originalValue, jsonValue.getTarget());
    }
}
