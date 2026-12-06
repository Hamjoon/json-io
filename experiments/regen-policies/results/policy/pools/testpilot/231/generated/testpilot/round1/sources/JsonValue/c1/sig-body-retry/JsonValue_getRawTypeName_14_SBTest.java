package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Fixed test for {@link JsonValue#getRawTypeName()}.
 * <p>
 * {@code JsonValue} is abstract, so we provide a minimal concrete subclass
 * that supplies the required abstract methods.  The subclass simply stores
 * the supplied value and type and returns them via {@code getValue()} and
 * {@code getType()}.  This is sufficient for exercising {@code getRawTypeName()}
 * which is implemented in the abstract base class.
 */
public class JsonValue_getRawTypeName_14_SBTest {

    /** Minimal concrete implementation of the abstract {@code JsonValue}. */
    private static final class TestJsonValue extends JsonValue {
        private final Object value;
        private final Type type;

        TestJsonValue(Object value, Type type) {
            super(value, type);
            this.value = value;
            this.type = type;
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public Type getType() {
            return type;
        }
    }

    @Test
    public void testGetRawTypeName() {
        // When a non‑null type is supplied, the raw class name should be returned.
        JsonValue withType = new TestJsonValue("dummy", List.class);
        assertEquals(List.class.getName(), withType.getRawTypeName());

        // When the type is null, the method should return null.
        JsonValue withoutType = new TestJsonValue(null, null);
        assertNull(withoutType.getRawTypeName());
    }
}
