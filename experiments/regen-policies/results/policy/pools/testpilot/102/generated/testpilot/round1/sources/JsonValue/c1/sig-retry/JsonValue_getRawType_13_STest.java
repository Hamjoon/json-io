package com.cedarsoftware.io;

import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.*;

public class JsonValue_getRawType_13_STest {

    /**
     * A minimal concrete subclass of {@link JsonValue}.  The original
     * {@code JsonValue} class is abstract in the version of json‑io used
     * for these tests, so we need a concrete implementation in order to
     * instantiate it.  The constructor simply forwards the supplied value
     * and raw type to the superclass constructor.
     */
    private static final class ConcreteJsonValue extends JsonValue {
        ConcreteJsonValue(Object value, Class<?> rawType) {
            super(value, rawType);
        }
    }

    @Test
    public void testGetRawType() {
        // The raw type we expect the JsonValue instance to report.
        Class<?> expectedRawType = HashMap.class;

        // Create a concrete JsonValue instance with the expected raw type.
        JsonValue jsonValue = new ConcreteJsonValue(new HashMap<>(), expectedRawType);

        // Verify that the instance was created and that getRawType() returns the
        // raw type supplied at construction time.
        assertNotNull("JsonValue instance should have been created", jsonValue);
        assertEquals("getRawType() should return the raw type supplied at construction",
                expectedRawType, jsonValue.getRawType());
    }
}
