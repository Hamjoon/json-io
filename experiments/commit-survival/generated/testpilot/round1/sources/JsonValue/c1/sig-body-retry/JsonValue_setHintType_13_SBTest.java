package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setHintType(Class)}.
 */
public class JsonValue_setHintType_13_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * required for the test.  Only the abstract {@code getValue} and
     * {@code setValue} methods are implemented – the hint‑type logic is
     * exercised via the public {@code setHintType} method.
     */
    private static final class ConcreteJsonValue extends JsonValue {
        ConcreteJsonValue(Object value) {
            super(value);
        }

        @Override
        public Object getValue() {
            return null;               // not used in this test
        }

        @Override
        public void setValue(Object value) {
            // no‑op – not used in this test
        }
    }

    @Test
    public void testSetHintType() throws Exception {
        // Arrange: create a JsonValue instance (value can be null – it is not used by setHintType)
        JsonValue jsonValue = new ConcreteJsonValue(null);

        // Act: set the hint type to a known class
        jsonValue.setHintType(String.class);

        // Assert: the private field "hintType" now holds the expected class
        Field hintField = JsonValue.class.getDeclaredField("hintType");
        hintField.setAccessible(true);
        Object storedHint = hintField.get(jsonValue);
        assertEquals("Hint type should be set to String.class", String.class, storedHint);

        // Act again: change the hint type to a different class
        jsonValue.setHintType(Integer.class);
        Object newStoredHint = hintField.get(jsonValue);
        assertEquals("Hint type should be updated to Integer.class", Integer.class, newStoredHint);

        // Act: clear the hint type by passing null
        jsonValue.setHintType(null);
        Object clearedHint = hintField.get(jsonValue);
        assertNull("Hint type should be null after setting null", clearedHint);
    }
}
