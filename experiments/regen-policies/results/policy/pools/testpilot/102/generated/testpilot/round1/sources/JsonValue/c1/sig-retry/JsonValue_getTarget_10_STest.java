package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#getTarget()}.
 * <p>
 * The original test attempted to instantiate {@code JsonValue} directly, but the class is abstract.
 * This version defines a minimal concrete subclass that implements the abstract members of
 * {@code JsonValue}. The subclass provides no‑op implementations sufficient for the test
 * to exercise the {@code getTarget()} method.
 */
public class JsonValue_getTarget_10_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract methods are implemented; all other behaviour is inherited.
     */
    private static class ConcreteJsonValue extends JsonValue {
        private Object value;
        private Class<?> type;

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
            return type;
        }

        @Override
        public void setType(Class<?> type) {
            this.type = type;
        }
    }

    @Test
    public void testGetTarget() throws Exception {
        // Create a fresh JsonValue instance (concrete subclass)
        JsonValue jsonValue = new ConcreteJsonValue();

        // ---- Scenario 1: non‑null target ------------------------------------
        // Prepare a distinct object to be used as the target
        String expectedTarget = "expectedTarget";

        // JsonValue does not expose a public setter for the target, so we set it
        // via reflection. The field name in the current json‑io implementation is
        // "target". If the implementation changes, the test will fail, which is
        // appropriate because the contract of getTarget would have changed.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonValue, expectedTarget);

        // Verify that getTarget returns the exact object we stored
        assertSame(
                "getTarget should return the object that was set as the target",
                expectedTarget,
                jsonValue.getTarget()
        );

        // ---- Scenario 2: null target ----------------------------------------
        // Reset the target to null
        targetField.set(jsonValue, null);

        // Verify that getTarget now returns null
        assertNull(
                "getTarget should return null when the internal target is null",
                jsonValue.getTarget()
        );
    }
}
