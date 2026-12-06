package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#setReferenceId(Long)}.
 */
public class JsonValue_setReferenceId_5_STest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * required for the test.  Only the abstract accessor/mutator methods
     * are implemented; the rest of the behaviour is inherited from the
     * abstract base class.
     */
    private static class TestJsonValue extends JsonValue {
        private Object value;
        private String type;

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }

        @Override
        public String getType() {
            return type;
        }

        @Override
        public void setType(String type) {
            this.type = type;
        }
    }

    @Test
    public void testSetReferenceId() throws Exception {
        // Arrange: create a concrete JsonValue instance
        JsonValue jsonValue = new TestJsonValue();

        // Act: set a non‑null reference id
        Long firstId = 123L;
        jsonValue.setReferenceId(firstId);

        // Assert: the private field that stores the reference id now holds the expected value
        Field refField = JsonValue.class.getDeclaredField("referenceId");
        refField.setAccessible(true);
        Object stored = refField.get(jsonValue);
        assertEquals("Reference id should be set to the value passed to setReferenceId",
                     firstId, stored);

        // Act: set the reference id to null (clearing it)
        jsonValue.setReferenceId(null);

        // Assert: the field is now null
        stored = refField.get(jsonValue);
        assertNull("Reference id should be cleared when setReferenceId(null) is called", stored);
    }
}
