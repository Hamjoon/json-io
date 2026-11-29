package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getType()}.
 */
public class JsonValue_getType_11_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Create a JsonValue instance via reflection (default constructor may be non‑public)
        JsonValue jsonValue = JsonValue.class.getDeclaredConstructor().newInstance();

        // Access the private 'type' field
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Determine the enum class used for the type field
        Class<?> enumClass = typeField.getType();
        @SuppressWarnings("unchecked")
        Class<? extends Enum<?>> enumType = (Class<? extends Enum<?>>) enumClass;

        // First scenario: set type to STRING and verify
        Object stringEnum = Enum.valueOf(enumType, "STRING");
        typeField.set(jsonValue, stringEnum);
        assertEquals("The type should be STRING", stringEnum, jsonValue.getType());

        // Second scenario: set type to ARRAY and verify
        Object arrayEnum = Enum.valueOf(enumType, "ARRAY");
        typeField.set(jsonValue, arrayEnum);
        assertEquals("The type should be ARRAY", arrayEnum, jsonValue.getType());
    }
}
