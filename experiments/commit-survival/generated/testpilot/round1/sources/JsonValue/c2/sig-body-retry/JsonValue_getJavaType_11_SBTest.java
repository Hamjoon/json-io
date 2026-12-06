package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getJavaType()}.
 *
 * The method should return {@code javaType} when it is non‑null,
 * otherwise it should fall back to {@code hintType}.
 */
public class JsonValue_getJavaType_11_SBTest {

    @Test
    public void testGetJavaType() throws Exception {
        // JsonValue does not have a no‑arg constructor. Use the existing
        // (package‑private) constructor that accepts the three fields and
        // initialise them with nulls so we can later set them via reflection.
        Constructor<JsonValue> ctor = JsonValue.class
                .getDeclaredConstructor(Object.class, Class.class, Class.class);
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance(null, null, null);

        // Access the private fields that back getJavaType()
        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        Field hintTypeField = JsonValue.class.getDeclaredField("hintType");
        hintTypeField.setAccessible(true);

        // -----------------------------------------------------------------
        // Scenario 1: javaType == null → should return hintType
        // -----------------------------------------------------------------
        javaTypeField.set(jsonValue, null);
        hintTypeField.set(jsonValue, String.class);
        assertEquals("When javaType is null, getJavaType() must return hintType",
                String.class, jsonValue.getJavaType());

        // -----------------------------------------------------------------
        // Scenario 2: javaType != null → should return javaType (ignoring hintType)
        // -----------------------------------------------------------------
        javaTypeField.set(jsonValue, Integer.class);
        // hintType stays as String.class, but should be ignored
        assertEquals("When javaType is non‑null, getJavaType() must return javaType",
                Integer.class, jsonValue.getJavaType());
    }
}
