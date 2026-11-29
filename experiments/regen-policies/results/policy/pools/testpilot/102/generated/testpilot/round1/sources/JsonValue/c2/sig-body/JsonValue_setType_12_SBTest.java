package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * Tests for {@link JsonValue#setType(java.lang.reflect.Type)}.
 */
public class JsonValue_setType_12_SBTest {

    // Simple generic class used to obtain a TypeVariable (an unresolved type)
    private static class Generic<T> { }

    /**
     * A thin subclass of {@link JsonValue} that makes the protected
     * {@code hasUnresolvedType(Type)} method visible for testing.
     * The default implementation in {@code JsonValue} is used, which
     * correctly identifies a {@code TypeVariable} as unresolved.
     */
    private static class TestJsonValue extends JsonValue {
        // expose the method for potential future use; not needed for current test
        @Override
        protected boolean hasUnresolvedType(Type type) {
            return super.hasUnresolvedType(type);
        }
    }

    @Test
    public void testSetType() throws Exception {
        // Create the test instance
        TestJsonValue value = new TestJsonValue();

        // Access the private 'type' field via reflection
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. Setting a resolved type (String.class) should store the type.
        // -----------------------------------------------------------------
        value.setType(String.class);
        assertEquals("Type should be set to String.class", String.class, typeField.get(value));

        // -----------------------------------------------------------------
        // 2. Setting the same type again must be a no‑op (no exception, no change).
        // -----------------------------------------------------------------
        value.setType(String.class); // same instance
        assertEquals("Type should remain String.class after setting the same type again",
                String.class, typeField.get(value));

        // -----------------------------------------------------------------
        // 3. Setting null must be ignored (no change).
        // -----------------------------------------------------------------
        value.setType(null);
        assertEquals("Type should remain String.class after setting null",
                String.class, typeField.get(value));

        // -----------------------------------------------------------------
        // 4. Setting Object.class when a non‑null type is already present must be ignored.
        // -----------------------------------------------------------------
        value.setType(Object.class);
        assertEquals("Type should remain String.class after attempting to set Object.class",
                String.class, typeField.get(value));

        // -----------------------------------------------------------------
        // 5. Setting an unresolved type (a TypeVariable) must throw JsonIoException.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TypeVariable<Class<Generic>> tv = Generic.class.getTypeParameters()[0];
        try {
            value.setType(tv);
            fail("Expected JsonIoException for unresolved type variable");
        } catch (JsonIoException e) {
            assertTrue("Exception message should mention 'Unresolved type'",
                    e.getMessage().contains("Unresolved type"));
        }

        // -----------------------------------------------------------------
        // 6. After the exception, the stored type must still be the original one.
        // -----------------------------------------------------------------
        assertEquals("Stored type must still be String.class after exception",
                String.class, typeField.get(value));
    }
}
