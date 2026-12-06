package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#getType()} method.
 *
 * The test creates a {@code JsonValue} instance via reflection, injects a known
 * {@code JsonValue.Type} value into the private {@code type} field and then
 * verifies that {@code getType()} returns exactly that value.
 *
 * This approach works regardless of the visibility of the constructors of
 * {@code JsonValue} and does not depend on any external JSON parsing logic.
 */
public class JsonValue_getType_11_SBTest {

    @Test
    public void testGetType() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a JsonValue instance using the no‑arg constructor (if it
        //    exists). If the class does not expose a public constructor we fall
        //    back to the default (no‑arg) constructor via reflection.
        // --------------------------------------------------------------------
        JsonValue jsonValue;
        try {
            jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            // If there is no no‑arg constructor, use the first available one
            // and pass nulls – the actual value does not matter for this test.
            java.lang.reflect.Constructor<?> ctor = JsonValue.class.getDeclaredConstructors()[0];
            ctor.setAccessible(true);
            // Build a dummy argument list of the appropriate length filled with nulls
            Object[] args = new Object[ctor.getParameterCount()];
            jsonValue = (JsonValue) ctor.newInstance(args);
        }

        // --------------------------------------------------------------------
        // 2. Resolve the nested enum type: JsonValue.Type
        // --------------------------------------------------------------------
        Class<?> typeEnumClass = Class.forName("com.cedarsoftware.io.JsonValue$Type");
        @SuppressWarnings("unchecked")
        Class<? extends Enum<?>> enumClass = (Class<? extends Enum<?>>) typeEnumClass;

        // Choose a concrete enum constant – any constant works. Use "STRING"
        // (the Cedar‑software library defines STRING, NUMBER, OBJECT, etc.).
        Enum<?> expectedEnum = Enum.valueOf(enumClass, "STRING");

        // --------------------------------------------------------------------
        // 3. Inject the enum constant into the private 'type' field of the instance.
        // --------------------------------------------------------------------
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);
        typeField.set(jsonValue, expectedEnum);

        // --------------------------------------------------------------------
        // 4. Verify that getType() returns the exact enum constant we set.
        // --------------------------------------------------------------------
        Object actual = jsonValue.getType();
        assertEquals("JsonValue#getType() should return the enum value that was set",
                     expectedEnum, actual);
    }
}
