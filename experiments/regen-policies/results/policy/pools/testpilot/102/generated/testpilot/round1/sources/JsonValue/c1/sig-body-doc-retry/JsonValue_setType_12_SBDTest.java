package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#setType(java.lang.reflect.Type)}.
 */
public class JsonValue_setType_12_SBDTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue} class.
     * Only the abstract accessor/mutator methods are implemented; the rest of the
     * functionality (including {@code setType}) is inherited from the base class.
     */
    private static class ConcreteJsonValue extends JsonValue {
        private Object value;
        private Class<?> valueClass;

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }

        @Override
        public Class<?> getValueClass() {
            return valueClass;
        }

        @Override
        public void setValueClass(Class<?> valueClass) {
            this.valueClass = valueClass;
        }
    }

    @Test
    public void testSetType() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a fresh JsonValue instance.
        // --------------------------------------------------------------------
        JsonValue jsonValue = new ConcreteJsonValue();

        // Helper to read the private 'type' field.
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Helper to read the private 'typeResolvedCache' field.
        Field cacheField = JsonValue.class.getDeclaredField("typeResolvedCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Type, Boolean> cache = (Map<Type, Boolean>) cacheField.get(jsonValue);

        // --------------------------------------------------------------------
        // 2. setType(null) – should be a no‑op, type stays null.
        // --------------------------------------------------------------------
        jsonValue.setType(null);
        assertNull("type should remain null after setType(null)", typeField.get(jsonValue));

        // --------------------------------------------------------------------
        // 3. set a concrete, resolvable type (String.class).
        // --------------------------------------------------------------------
        jsonValue.setType(String.class);
        assertEquals("type should be set to String.class", String.class, typeField.get(jsonValue));
        assertTrue("cache must contain String.class as resolved", cache.get(String.class));

        // --------------------------------------------------------------------
        // 4. set the same type again – no change, no exception.
        // --------------------------------------------------------------------
        jsonValue.setType(String.class);
        assertEquals("type should still be String.class after redundant set", String.class, typeField.get(jsonValue));

        // --------------------------------------------------------------------
        // 5. set Object.class when a concrete type is already present – should be ignored.
        // --------------------------------------------------------------------
        jsonValue.setType(Object.class);
        assertEquals("type should remain String.class after attempting to set Object.class", String.class, typeField.get(jsonValue));

        // --------------------------------------------------------------------
        // 6. Attempt to set an unresolved type (a TypeVariable). Expect JsonIoException.
        // --------------------------------------------------------------------
        // Create a generic class to obtain a TypeVariable.
        class Generic<T> {}
        TypeVariable<?> tv = Generic.class.getTypeParameters()[0]; // represents T

        try {
            jsonValue.setType(tv);
            fail("Expected JsonIoException when setting an unresolved TypeVariable");
        } catch (JsonIoException e) {
            assertTrue("Exception message should mention 'Unresolved type'", e.getMessage().contains("Unresolved type"));
        }

        // --------------------------------------------------------------------
        // 7. Verify that after the exception the internal type is unchanged.
        // --------------------------------------------------------------------
        assertEquals("type should still be String.class after failed set", String.class, typeField.get(jsonValue));

        // --------------------------------------------------------------------
        // 8. Verify cache entry for the TypeVariable is stored as false (unresolved).
        // --------------------------------------------------------------------
        assertEquals("Cache should record the TypeVariable as unresolved (false)",
                Boolean.FALSE, cache.get(tv));
    }
}
