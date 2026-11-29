package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setHintType(Class)}.
 */
public class JsonValue_setHintType_13_STest {

    /**
     * Concrete subclass of {@link JsonValue} used for testing.
     * <p>
     * {@code JsonValue} is abstract in the json‑io library, therefore it cannot be
     * instantiated directly.  This simple subclass provides a public no‑arg
     * constructor that simply forwards to the package‑private constructor of the
     * superclass.
     */
    private static final class TestJsonValue extends JsonValue {
        TestJsonValue() {
            super(); // package‑private constructor is accessible because the subclass is in the same package
        }
    }

    @Test
    public void testSetHintType() throws Exception {
        // Arrange: create a concrete JsonValue instance
        JsonValue jsonValue = new TestJsonValue();

        // Access the private 'hintType' field to verify the effect of setHintType
        Field hintField = JsonValue.class.getDeclaredField("hintType");
        hintField.setAccessible(true);

        // Act & Assert: set a non‑null hint type and verify the field is updated
        Class<?> expectedHint = java.util.ArrayList.class;
        jsonValue.setHintType(expectedHint);
        assertEquals("Hint type should be set to the provided class",
                expectedHint, hintField.get(jsonValue));

        // Act & Assert: set a null hint type and verify the field is cleared
        jsonValue.setHintType(null);
        assertNull("Hint type should be cleared when null is supplied",
                hintField.get(jsonValue));
    }
}
