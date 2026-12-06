package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Primitives}.
 *
 * The tests cover:
 *   • Normal usage with primitive types, wrapper classes and non‑primitive classes.
 *   • All native‑JSON types defined in {@code Primitives.NATIVE_JSON_TYPES}.
 *   • Edge‑case scenarios such as {@code null} arguments, shadowed class names,
 *     array types, and types that are deliberately not part of the supported sets.
 */
public class PrimitivesTest {

    /* -------------------------------------------------
     *  Tests for Primitives.isPrimitive(Class<?>)
     * ------------------------------------------------- */

    @Test
    public void testIsPrimitiveWithPrimitiveTypes() {
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
    }

    @Test
    public void testIsPrimitiveWithWrapperTypes() {
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
    }

    @Test
    public void testIsPrimitiveWithNonPrimitiveTypes() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(Object[].class));
        assertFalse(Primitives.isPrimitive(int[].class));
        // void is a primitive type in the JVM, but the method treats it as non‑primitive for its purpose
        assertFalse(Primitives.isPrimitive(void.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitiveWithNull() {
        Primitives.isPrimitive(null);
    }

    /**
     * Edge case: a class named {@code Integer} that is *not* {@code java.lang.Integer}.
     * The method should return false because the supplied class is not the wrapper type.
     */
    private static class Integer { }

    @Test
    public void testIsPrimitiveWithShadowedWrapperClass() {
        assertFalse(Primitives.isPrimitive(Integer.class));
    }

    /* -------------------------------------------------
     *  Tests for Primitives.isNativeJsonType(Class<?>)
     * ------------------------------------------------- */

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
        assertFalse(Primitives.isNativeJsonType(Integer.class));
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(int[].class));
        assertFalse(Primitives.isNativeJsonType(String[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonTypeWithNull() {
        Primitives.isNativeJsonType(null);
    }

    /**
     * Edge case: primitive types that are also present in the native‑JSON set.
     * Verifies that the method correctly recognises primitive {@code long},
     * {@code double} and {@code boolean}.
     */
    @Test
    public void testIsNativeJsonTypePrimitiveMatchesWrapper() {
        assertTrue(Primitives.isNativeJsonType(long.class));
        assertTrue(Primitives.isNativeJsonType(double.class));
        assertTrue(Primitives.isNativeJsonType(boolean.class));
    }

    /**
     * Edge case: an array of a native JSON type (e.g., {@code String[]}) is *not*
     * itself a native JSON type according to the current implementation.
     */
    @Test
    public void testIsNativeJsonTypeArrayOfString() {
        assertFalse(Primitives.isNativeJsonType(String[].class));
    }
}
