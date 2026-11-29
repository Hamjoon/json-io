package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test that verifies the {@link JsonValue#getId()} method works correctly.
 * <p>
 * The original test failed because {@code JsonValue} is abstract and cannot be
 * instantiated directly.  To fix this we create a minimal concrete subclass
 * inside the test that implements the abstract methods required by the
 * library.  This subclass does not need any real behaviour – it only exists
 * so that we can construct an instance and exercise the {@code getId()}
 * accessor.
 * </p>
 */
public class JsonValue_getId_15_SBTest {

    /** Minimal concrete implementation of the abstract {@link JsonValue}. */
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
    }

    @Test
    public void testGetId() throws Exception {
        // Create a JsonValue instance using the concrete test subclass.
        JsonValue jsonValue = new TestJsonValue();

        // By default the internal id field should be 0 (the primitive default).
        assertEquals("Default id should be 0", 0L, jsonValue.getId());

        // Use reflection to set the private 'id' field to a known value.
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 987654321L;
        idField.setLong(jsonValue, expectedId);

        // Verify that getId() returns the value we injected.
        assertEquals("getId() should return the value set via reflection",
                     expectedId, jsonValue.getId());
    }
}
