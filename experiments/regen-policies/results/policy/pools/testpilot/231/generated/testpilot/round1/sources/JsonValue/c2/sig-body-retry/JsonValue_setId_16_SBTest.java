package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setId(long)}.
 */
public class JsonValue_setId_16_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * required for testing the {@code setId} method.
     */
    private static class ConcreteJsonValue extends JsonValue {
        @Override
        public void write(JsonWriter writer) {
            // No‑op: we only need a concrete instance to test setId().
        }
    }

    @Test
    public void testSetId() {
        // Arrange – create a concrete JsonValue instance
        JsonValue jsonValue = new ConcreteJsonValue();

        // Act & Assert – set a positive id and verify via reflection
        jsonValue.setId(12345L);
        assertFieldEquals(jsonValue, 12345L);

        // Act & Assert – set zero and verify
        jsonValue.setId(0L);
        assertFieldEquals(jsonValue, 0L);

        // Act & Assert – set a negative id and verify
        jsonValue.setId(-9876L);
        assertFieldEquals(jsonValue, -9876L);
    }

    /**
     * Helper that uses reflection to read the private {@code id} field from {@link JsonValue}
     * and asserts that it matches the expected value.
     */
    private static void assertFieldEquals(JsonValue target, long expected) {
        try {
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            long actual = (Long) idField.get(target);
            assertEquals("JsonValue.id should be set correctly", expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access JsonValue.id field via reflection: " + e);
        }
    }
}
