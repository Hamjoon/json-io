package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class PrimitivesTest {

    // ----------------------------------------------------------------------
    // List of public methods (extracted from Primitives)
    // ----------------------------------------------------------------------
    // public static boolean isPrimitive(Class<?> c)
    // public static boolean isNativeJsonType(Class<?> c)

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------
    @Test
    public void testIsPrimitiveWithPrimitiveTypes() {
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
    }

    @Test
    public void testIsPrimitiveWithWrapperTypes() {
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
    }

    @Test
    public void testIsPrimitiveWithNonPrimitiveTypes() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(Object[].class));
        assertFalse(Primitives.isPrimitive(void.class)); // void is not considered a primitive value type here
    }

    @Test
    public void testIsNativeJsonTypeWithSupportedTypes() {
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(long.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(double.class));
        assertTrue(Primitives.isNativeJsonType(String.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(boolean.class));
        assertTrue(Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void testIsNativeJsonTypeWithUnsupportedTypes() {
        // Primitive wrappers that are NOT in the native JSON set
        assertFalse(Primitives.isNativeJsonType(Integer.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(Short.class));
        // Primitive types not listed explicitly
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        // Other object types
        assertFalse(Primitives.isNativeJsonType(Object.class));
        // Array of primitives (e.g., int[])
        assertFalse(Primitives.isNativeJsonType(int[].class));
    }

    // ----------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testIsPrimitiveWithNullArgument() {
        Primitives.isPrimitive(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonTypeWithNullArgument() {
        Primitives.isNativeJsonType(null);
    }

    // Additional edge case: verify that a Class object that is itself an array type but not Object[]
    // is correctly handled as non‑native JSON.
    @Test
    public void testIsNativeJsonTypeWithArrayTypes() {
        assertFalse(Primitives.isNativeJsonType(String[].class));
        assertFalse(Primitives.isNativeJsonType(int[][].class));
    }
}
