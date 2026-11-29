package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_setJavaType_12_SBTest {

    @Test
    public void testSetJavaType() throws Exception {
        // JsonValue is abstract – use a concrete subclass (JsonObject) for testing.
        JsonValue jsonValue = new JsonObject();

        // Access the private fields that setJavaType manipulates
        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        Field hintTypeField = JsonValue.class.getDeclaredField("hintType");
        hintTypeField.setAccessible(true);

        // Initially both fields should be null
        assertNull("javaType should start as null", javaTypeField.get(jsonValue));
        assertNull("hintType should start as null", hintTypeField.get(jsonValue));

        // First call – hintType is null, so it should be set to the same value as javaType
        jsonValue.setJavaType(String.class);
        assertEquals("javaType should be set to String.class", String.class, javaTypeField.get(jsonValue));
        assertEquals("hintType should be set to String.class when it was null", String.class, hintTypeField.get(jsonValue));

        // Manually set hintType to a different class to test the second branch
        hintTypeField.set(jsonValue, Integer.class);

        // Second call – hintType is already non‑null, it must remain unchanged
        jsonValue.setJavaType(Double.class);
        assertEquals("javaType should be updated to Double.class", Double.class, javaTypeField.get(jsonValue));
        assertEquals("hintType should remain Integer.class because it was already set", Integer.class, hintTypeField.get(jsonValue));
    }
}
