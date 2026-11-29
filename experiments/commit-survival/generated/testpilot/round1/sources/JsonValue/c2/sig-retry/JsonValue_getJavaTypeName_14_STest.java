package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_getJavaTypeName_14_STest {

    @Test
    public void testGetJavaTypeName() throws Exception {
        // Case 1: javaTypeName is explicitly set (via reflection to avoid relying on a specific constructor)
        JsonValue explicit = new JsonString("sample");               // concrete subclass of JsonValue
        Field javaTypeNameField = JsonValue.class.getDeclaredField("javaTypeName");
        javaTypeNameField.setAccessible(true);
        javaTypeNameField.set(explicit, "java.lang.String");
        assertEquals("java.lang.String", explicit.getJavaTypeName());

        // Case 2: javaTypeName is not set – the method should fall back to the value's class name
        JsonValue fallback = new JsonNumber(42);                     // another concrete subclass
        assertEquals(Integer.class.getName(), fallback.getJavaTypeName());
    }
}
