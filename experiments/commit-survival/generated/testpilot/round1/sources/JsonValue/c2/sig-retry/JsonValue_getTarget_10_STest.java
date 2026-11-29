package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonValue#getTarget()}.
 * <p>
 * The original test failed because {@code JsonValue} is abstract and cannot be instantiated
 * directly.  To test the concrete behaviour of {@code getTarget()} we create a minimal
 * concrete subclass that implements the abstract members of {@code JsonValue}.  The
 * implementation of those members is irrelevant for this test – they simply satisfy the
 * compiler – because the test only exercises the private {@code target} field via reflection.
 */
public class JsonValue_getTarget_10_STest {

    /** Minimal concrete implementation of the abstract {@code JsonValue}. */
    private static class ConcreteJsonValue extends JsonValue {
        @Override public Object getValue() { return null; }
        @Override public void setValue(Object value) { /* no‑op */ }
        @Override public Class<?> getType() { return null; }
        @Override public void setType(Class<?> type) { /* no‑op */ }
    }

    @Test
    public void testGetTarget() throws Exception {
        // Create a concrete JsonValue instance
        JsonValue jsonValue = new ConcreteJsonValue();

        // Initially the target should be null
        assertNull("Initial target should be null", jsonValue.getTarget());

        // Prepare a sample target object
        String expectedTarget = "sampleTarget";

        // Use reflection to set the private 'target' field (covers cases where no public setter exists)
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonValue, expectedTarget);

        // Verify that getTarget returns the object we set
        assertSame("getTarget should return the object that was set", expectedTarget, jsonValue.getTarget());
    }
}
