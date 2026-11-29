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
        // Arrange – create a concrete instance of the abstract JsonValue
        JsonValue jsonValue = new JsonValue() {
            @Override
            public Object getValue() {
                return null;
            }

            @Override
            public void setValue(Object value) {
                // no‑op for test
            }
        };
        long expectedId = 123456789L;

        // Act
        jsonValue.setId(expectedId);

        // Assert – use reflection to read the private 'id' field
        try {
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            long actualId = (Long) idField.get(jsonValue);
            assertEquals("The id field should be set to the value passed to setId()", expectedId, actualId);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'id' field via reflection: " + e);
        }
    }
}
