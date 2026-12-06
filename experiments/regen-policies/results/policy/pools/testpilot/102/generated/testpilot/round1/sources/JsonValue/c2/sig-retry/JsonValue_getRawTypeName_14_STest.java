package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link JsonValue#getRawTypeName()}.
 * <p>
 * {@code JsonValue} is abstract, so we provide a minimal concrete subclass that
 * simply forwards the constructor arguments to the super‑class and supplies stub
 * implementations for the abstract methods.  The behaviour of {@code getRawTypeName()}
 * is independent of those methods, allowing us to verify it directly.
 */
public class JsonValue_getRawTypeName_14_STest {

    /** Minimal concrete implementation of the abstract {@code JsonValue}. */
    private static final class ConcreteJsonValue extends JsonValue {
        ConcreteJsonValue(Object value, String rawTypeName) {
            super(value, rawTypeName);
        }

        // -----------------------------------------------------------------
        // The abstract methods of JsonValue are stubbed out – they are not
        // needed for the purpose of this test.
        // -----------------------------------------------------------------
        @Override
        public JsonValueType getValueType() {
            return null;               // stub
        }

        @Override
        public String getTypeName() {
            return null;               // stub
        }

        @Override
        public Object getValue() {
            return super.getValue();   // delegate to the protected field in JsonValue
        }
    }

    @Test
    public void testGetRawTypeName() {
        // JsonValue constructed with an explicit raw type name
        JsonValue withType = new ConcreteJsonValue("sample", "java.lang.String");
        assertEquals("java.lang.String", withType.getRawTypeName());

        // JsonValue constructed without a raw type name (null)
        JsonValue withoutType = new ConcreteJsonValue(42, null);
        assertNull(withoutType.getRawTypeName());
    }
}
