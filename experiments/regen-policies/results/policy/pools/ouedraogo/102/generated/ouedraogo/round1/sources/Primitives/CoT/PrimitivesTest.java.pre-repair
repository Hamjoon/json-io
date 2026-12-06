package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PrimitivesTest {

    /* -------------------------------------------------
     *  Tests for Primitives.isPrimitive(Class<?>)
     * ------------------------------------------------- */

    @Test
    public void testIsPrimitive_WithPrimitiveTypes_ShouldReturnTrue() {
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

    @Test
    public void testIsPrimitive_WithNonPrimitiveTypes_ShouldReturnFalse() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(Object[].class));
        assertFalse(Primitives.isPrimitive(Void.class));
        assertFalse(Primitives.isPrimitive(void.class));

        // Custom user class
        class Custom {}
        assertFalse(Primitives.isPrimitive(Custom.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitive_WithNullArgument_ShouldThrowNPE() {
        Primitives.isPrimitive(null);
    }

    /* -------------------------------------------------
     *  Tests for Primitives.isNativeJsonType(Class<?>)
     * ------------------------------------------------- */

    @Test
    public void testIsNativeJsonType_WithKnownNativeTypes_ShouldReturnTrue() {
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
    public void testIsNativeJsonType_WithOtherTypes_ShouldReturnFalse() {
        // Primitive types that are NOT in the set
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(char.class));

        // Wrapper types that are NOT in the set
        assertFalse(Primitives.isNativeJsonType(Integer.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(Short.class));
        assertFalse(Primitives.isNativeJsonType(Byte.class));

        // Completely unrelated types
        assertFalse(Primitives.isNativeJsonType(StringBuilder.class));
        assertFalse(Primitives.isNativeJsonType(Object.class));

        // Array of primitives (not Object[])
        assertFalse(Primitives.isNativeJsonType(int[].class));
        assertFalse(Primitives.isNativeJsonType(double[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonType_WithNullArgument_ShouldThrowNPE() {
        Primitives.isNativeJsonType(null);
    }
}
