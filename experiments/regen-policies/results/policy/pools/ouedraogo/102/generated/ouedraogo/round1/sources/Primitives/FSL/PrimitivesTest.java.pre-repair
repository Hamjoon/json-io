package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class PrimitivesTest {

    /* ----------------------------------------------------------------------
     * Tests for isPrimitive(Class<?>)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsPrimitiveWithJavaPrimitives() {
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
        // void is also a primitive according to Class.isPrimitive()
        assertTrue(Primitives.isPrimitive(void.class));
    }

    @Test
    public void testIsPrimitiveWithWrapperClasses() {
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
    public void testIsPrimitiveWithNonPrimitiveClasses() {
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(Object[].class));
        assertFalse(Primitives.isPrimitive(void[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitiveWithNull() {
        Primitives.isPrimitive(null);
    }

    /* ----------------------------------------------------------------------
     * Tests for isNativeJsonType(Class<?>)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsNativeJsonTypePositiveCases() {
        // Primitive long and its wrapper
        assertTrue(Primitives.isNativeJsonType(long.class));
        assertTrue(Primitives.isNativeJsonType(Long.class));

        // Primitive double and its wrapper
        assertTrue(Primitives.isNativeJsonType(double.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));

        // String (not a primitive but a native JSON type)
        assertTrue(Primitives.isNativeJsonType(String.class));

        // Primitive boolean and its wrapper
        assertTrue(Primitives.isNativeJsonType(boolean.class));
        assertTrue(Primitives.isNativeJsonType(Boolean.class));

        // Object array (Object[])
        assertTrue(Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void testIsNativeJsonTypeNegativeCases() {
        // Primitive int and its wrapper are NOT native JSON types
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(Integer.class));

        // Primitive float and its wrapper
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(Float.class));

        // Primitive char and its wrapper
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));

        // Primitive short and its wrapper
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(Short.class));

        // Byte and its primitive
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(Byte.class));

        // Some unrelated classes
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(String[].class));
        assertFalse(Primitives.isNativeJsonType(int[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonTypeWithNull() {
        Primitives.isNativeJsonType(null);
    }
}
