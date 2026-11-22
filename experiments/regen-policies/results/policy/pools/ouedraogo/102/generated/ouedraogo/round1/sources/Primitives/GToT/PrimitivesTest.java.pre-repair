package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PrimitivesTest {

    /* -------------------------------------------------------------
     *  Tests for Primitives.isPrimitive(Class<?>)
     * ------------------------------------------------------------- */

    @Test
    public void isPrimitive_ShouldReturnTrue_ForPrimitiveTypes() {
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
    }

    @Test
    public void isPrimitive_ShouldReturnTrue_ForWrapperTypes() {
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
    }

    @Test
    public void isPrimitive_ShouldReturnFalse_ForNonPrimitiveTypes() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(Object[].class));
        assertFalse(Primitives.isPrimitive(Void.class)); // Void is not a primitive nor a wrapper
    }

    @Test(expected = NullPointerException.class)
    public void isPrimitive_ShouldThrowNPE_WhenClassIsNull() {
        Primitives.isPrimitive(null);
    }

    /* -------------------------------------------------------------
     *  Tests for Primitives.isNativeJsonType(Class<?>)
     * ------------------------------------------------------------- */

    @Test
    public void isNativeJsonType_ShouldReturnTrue_ForDeclaredNativeJsonTypes() {
        // Primitive long and wrapper Long
        assertTrue(Primitives.isNativeJsonType(long.class));
        assertTrue(Primitives.isNativeJsonType(Long.class));

        // Primitive double and wrapper Double
        assertTrue(Primitives.isNativeJsonType(double.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));

        // String and Boolean (both primitive and wrapper)
        assertTrue(Primitives.isNativeJsonType(String.class));
        assertTrue(Primitives.isNativeJsonType(boolean.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));

        // Object array type
        assertTrue(Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void isNativeJsonType_ShouldReturnFalse_ForTypesNotInSet() {
        assertFalse(Primitives.isNativeJsonType(int.class));      // not listed
        assertFalse(Primitives.isNativeJsonType(Integer.class)); // not listed
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(Byte.class));
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(Short.class));
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(void.class));
    }

    @Test(expected = NullPointerException.class)
    public void isNativeJsonType_ShouldThrowNPE_WhenClassIsNull() {
        Primitives.isNativeJsonType(null);
    }

    /* -------------------------------------------------------------
     *  Additional edge‑case verification using Hamcrest for readability
     * ------------------------------------------------------------- */

    @Test
    public void primitiveAndWrapperSets_ShouldContainExactlyExpectedClasses() {
        // Verify that the internal static sets contain the expected number of entries.
        // This indirectly checks that future modifications to the static initializer
        // would be caught by the test suite.
        assertThat(Primitives.PRIMITIVE_WRAPPERS, hasSize(8));
        assertThat(Primitives.NATIVE_JSON_TYPES, hasSize(8));
    }
}
