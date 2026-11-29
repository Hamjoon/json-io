package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#getId()}.
 * <p>
 * The original test failed because {@code JsonValue} is abstract and cannot be instantiated
 * directly.  To exercise the concrete {@code getId()} implementation we create a minimal
 * concrete subclass that supplies the required abstract members.
 */
public class JsonValue_getId_15_STest {

    /**
     * Simple concrete implementation of the abstract {@code JsonValue} class.
     * It stores the supplied value in a field and returns it from {@code getValue()}
     * and {@code setValue(Object)}.
     */
    private static final class TestJsonValue extends JsonValue {
        private Object storedValue;

        public TestJsonValue(Object value, long id) {
            super(value, id);
            this.storedValue = value;
        }

        @Override
        public Object getValue() {
            return storedValue;
        }

        @Override
        public void setValue(Object value) {
            this.storedValue = value;
        }
    }

    @Test
    public void testGetId() {
        // Arrange: create a JsonValue with a known id
        long expectedId = 123456789L;
        JsonValue jsonValue = new TestJsonValue("sample value", expectedId);

        // Act: retrieve the id via the getter
        long actualId = jsonValue.getId();

        // Assert: the returned id matches the one supplied at construction
        assertEquals("JsonValue#getId() should return the id supplied to the constructor",
                     expectedId, actualId);
    }
}
