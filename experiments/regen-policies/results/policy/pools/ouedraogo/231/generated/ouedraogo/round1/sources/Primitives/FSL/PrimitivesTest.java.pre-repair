package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PrimitivesTest {

    // -----------------------------------------------------------------
    // isPrimitive() tests
    // -----------------------------------------------------------------

    @Test
    public void isPrimitiveShouldReturnTrueForAllJavaPrimitives() {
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
    public void isPrimitiveShouldReturnTrueForAllWrapperTypes() {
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
    public void isPrimitiveShouldReturnFalseForNonPrimitiveNonWrapperTypes() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(Object[].class));
        assertFalse(Primitives.isPrimitive(void.class));
        assertFalse(Primitives.isPrimitive(Void.class));
    }

    @Test(expected = NullPointerException.class)
    public void isPrimitiveShouldThrowNPEWhenClassIsNull() {
        Primitives.isPrimitive(null);
    }

    // -----------------------------------------------------------------
    // isNativeJsonType() tests
    // -----------------------------------------------------------------

    @Test
    public void isNativeJsonTypeShouldReturnTrueForConfiguredJsonNativeTypes() {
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
    public void isNativeJsonTypeShouldReturnFalseForOtherPrimitivesAndWrappers() {
        // Primitive types that are NOT in NATIVE_JSON_TYPES
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(short.class));

        // Wrapper types that are NOT in NATIVE_JSON_TYPES
        assertFalse(Primitives.isNativeJsonType(Integer.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(Byte.class));
        assertFalse(Primitives.isNativeJsonType(Short.class));
    }

    @Test
    public void isNativeJsonTypeShouldReturnFalseForNonJsonTypes() {
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(String[].class));
        assertFalse(Primitives.isNativeJsonType(int[].class));
    }

    @Test(expected = NullPointerException.class)
    public void isNativeJsonTypeShouldThrowNPEWhenClassIsNull() {
        Primitives.isNativeJsonType(null);
    }

    // -----------------------------------------------------------------
    // Additional sanity checks using Hamcrest for readability
    // -----------------------------------------------------------------

    @Test
    public void primitiveAndNativeJsonTypeSetsShouldBeDisjointExceptForOverlap() {
        // The only overlap between PRIMITIVE_WRAPPERS and NATIVE_JSON_TYPES is Long, Double,
        // Boolean and their primitive counterparts. Verify that expectation with Hamcrest.
        // Long and Double wrappers are present in both sets.
        assertThat(Primitives.isPrimitive(Long.class), is(true));
        assertThat(Primitives.isNativeJsonType(Long.class), is(true));

        assertThat(Primitives.isPrimitive(Double.class), is(true));
        assertThat(Primitives.isNativeJsonType(Double.class), is(true));

        assertThat(Primitives.isPrimitive(Boolean.class), is(true));
        assertThat(Primitives.isNativeJsonType(Boolean.class), is(true));
    }
}
