package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setId(long)}.
 */
public class JsonValue_setId_16_SBTest {

    @Test
    public void testSetId() {
        // Arrange – create a JsonValue instance (default constructor is public)
        JsonValue jsonValue = new JsonValue();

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
