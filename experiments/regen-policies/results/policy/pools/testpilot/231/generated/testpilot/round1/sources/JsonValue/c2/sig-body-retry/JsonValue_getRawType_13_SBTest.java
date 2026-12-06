package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Test that {@link JsonValue#getRawType()} correctly returns the raw class for both
 * non‑generic and generic type arguments.
 *
 * The original test attempted to instantiate {@code JsonValue} directly, but
 * {@code JsonValue} is abstract in the current library version.  To keep the test
 * focused on the behaviour of {@code getRawType()} we provide a minimal concrete
 * subclass that implements the abstract contract.
 */
public class JsonValue_getRawType_13_SBTest {

    /** Simple concrete implementation of the abstract {@link JsonValue}. */
    private static final class ConcreteJsonValue extends JsonValue {
        private final Object storedValue;
        private final Type storedType;

        ConcreteJsonValue(Object value, Type type) {
            super(value, type);
            this.storedValue = value;
            this.storedType = type;
        }

        @Override
        public Object getValue() {
            return storedValue;
        }

        @Override
        public Type getType() {
            return storedType;
        }
    }

    /** Helper class to expose a generic field for reflection. */
    private static class Dummy {
        List<String> list;
    }

    @Test
    public void testGetRawType() throws Exception {
        // Simple non‑generic type
        JsonValue simple = new ConcreteJsonValue(null, String.class);
        assertEquals("Raw type of String.class should be String.class",
                     String.class, simple.getRawType());

        // Generic type: List<String>
        Field field = Dummy.class.getDeclaredField("list");
        Type genericType = field.getGenericType(); // java.util.List<java.lang.String>
        JsonValue generic = new ConcreteJsonValue(null, genericType);
        assertEquals("Raw type of List<String> should be List.class",
                     List.class, generic.getRawType());
    }
}
