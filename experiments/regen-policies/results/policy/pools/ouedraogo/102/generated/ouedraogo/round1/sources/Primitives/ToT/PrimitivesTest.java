package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;

import static org.junit.Assert.*;

public class PrimitivesTest {

    /* -------------------------------------------------
     * Tests for Primitives.isPrimitive(Class<?>)
     * ------------------------------------------------- */

    // Expert 1: typical primitive types
    @Test
    public void testIsPrimitive_WithJavaPrimitives_ShouldReturnTrue() {
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
    }

    // Expert 2: wrapper classes that are considered primitive by this utility
    @Test
    public void testIsPrimitive_WithWrapperTypes_ShouldReturnTrue() {
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
    }

    // Expert 3: non‑primitive and edge cases
    @Test
    public void testIsPrimitive_WithNonPrimitiveTypes_ShouldReturnFalse() {
        // Regular class
        assertFalse(Primitives.isPrimitive(String.class));
        // Array type (even if element type is primitive)
        assertFalse(Primitives.isPrimitive(int[].class));
        // Void.class is not a primitive nor a wrapper in the set
        assertFalse(Primitives.isPrimitive(void.class));
        // Custom class
        assertFalse(Primitives.isPrimitive(Object.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitive_WithNull_ShouldThrowNPE() {
        Primitives.isPrimitive(null);
    }

    /* -------------------------------------------------
     * Tests for Primitives.isNativeJsonType(Class<?>)
     * ------------------------------------------------- */

    // Expert 1: all native JSON types listed in the static initializer
    @Test
    public void testIsNativeJsonType_WithDeclaredNativeJsonTypes_ShouldReturnTrue() {
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(long.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(double.class));
        assertTrue(Primitives.isNativeJsonType(String.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(boolean.class));
        assertTrue(Primitives.isNativeJsonType(Object[].class));
    }

    // Expert 2: types that are NOT native JSON types
    @Test
    public void testIsNativeJsonType_WithNonNativeTypes_ShouldReturnFalse() {
        // Primitive wrappers not listed (e.g., Integer, Float, Character, Short, Byte)
        assertFalse(Primitives.isNativeJsonType(Integer.class));
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(Short.class));
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(Byte.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        // Completely unrelated class
        assertFalse(Primitives.isNativeJsonType(java.util.Date.class));
    }

    // Expert 3: edge cases and error handling
    @Test
    public void testIsNativeJsonType_WithArrayOfPrimitives_ShouldReturnFalse() {
        // int[] is not in the native JSON set (only Object[] is)
        assertFalse(Primitives.isNativeJsonType(int[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonType_WithNull_ShouldThrowNPE() {
        Primitives.isNativeJsonType(null);
    }
}
