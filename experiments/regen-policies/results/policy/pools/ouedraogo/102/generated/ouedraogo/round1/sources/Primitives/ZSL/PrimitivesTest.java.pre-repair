package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PrimitivesTest {

    // ------------------------------------------------------------------------
    // isPrimitive() tests
    // ------------------------------------------------------------------------

    @Test
    public void testIsPrimitiveWithPrimitiveTypes() {
        assertTrue("int primitive should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("long primitive should be primitive", Primitives.isPrimitive(long.class));
        assertTrue("boolean primitive should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("char primitive should be primitive", Primitives.isPrimitive(char.class));
        assertTrue("byte primitive should be primitive", Primitives.isPrimitive(byte.class));
        assertTrue("short primitive should be primitive", Primitives.isPrimitive(short.class));
        assertTrue("float primitive should be primitive", Primitives.isPrimitive(float.class));
        assertTrue("double primitive should be primitive", Primitives.isPrimitive(double.class));
    }

    @Test
    public void testIsPrimitiveWithWrapperTypes() {
        assertTrue("Integer wrapper should be primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Long wrapper should be primitive", Primitives.isPrimitive(Long.class));
        assertTrue("Boolean wrapper should be primitive", Primitives.isPrimitive(Boolean.class));
        assertTrue("Character wrapper should be primitive", Primitives.isPrimitive(Character.class));
        assertTrue("Byte wrapper should be primitive", Primitives.isPrimitive(Byte.class));
        assertTrue("Short wrapper should be primitive", Primitives.isPrimitive(Short.class));
        assertTrue("Float wrapper should be primitive", Primitives.isPrimitive(Float.class));
        assertTrue("Double wrapper should be primitive", Primitives.isPrimitive(Double.class));
    }

    @Test
    public void testIsPrimitiveWithNonPrimitiveTypes() {
        assertFalse("String is not a primitive", Primitives.isPrimitive(String.class));
        assertFalse("Object is not a primitive", Primitives.isPrimitive(Object.class));
        assertFalse("Object[] is not a primitive", Primitives.isPrimitive(Object[].class));
        assertFalse("Custom class is not a primitive", Primitives.isPrimitive(PrimitivesTest.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitiveWithNullThrowsNPE() {
        Primitives.isPrimitive(null);
    }

    // ------------------------------------------------------------------------
    // isNativeJsonType() tests
    // ------------------------------------------------------------------------

    @Test
    public void testIsNativeJsonTypeWithSupportedTypes() {
        assertTrue("Long wrapper should be native JSON type", Primitives.isNativeJsonType(Long.class));
        assertTrue("long primitive should be native JSON type", Primitives.isNativeJsonType(long.class));
        assertTrue("Double wrapper should be native JSON type", Primitives.isNativeJsonType(Double.class));
        assertTrue("double primitive should be native JSON type", Primitives.isNativeJsonType(double.class));
        assertTrue("String should be native JSON type", Primitives.isNativeJsonType(String.class));
        assertTrue("Boolean wrapper should be native JSON type", Primitives.isNativeJsonType(Boolean.class));
        assertTrue("boolean primitive should be native JSON type", Primitives.isNativeJsonType(boolean.class));
        assertTrue("Object[] should be native JSON type", Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void testIsNativeJsonTypeWithUnsupportedTypes() {
        assertFalse("Integer wrapper is not a native JSON type", Primitives.isNativeJsonType(Integer.class));
        assertFalse("int primitive is not a native JSON type", Primitives.isNativeJsonType(int.class));
        assertFalse("Float wrapper is not a native JSON type", Primitives.isNativeJsonType(Float.class));
        assertFalse("float primitive is not a native JSON type", Primitives.isNativeJsonType(float.class));
        assertFalse("Character wrapper is not a native JSON type", Primitives.isNativeJsonType(Character.class));
        assertFalse("char primitive is not a native JSON type", Primitives.isNativeJsonType(char.class));
        assertFalse("Byte wrapper is not a native JSON type", Primitives.isNativeJsonType(Byte.class));
        assertFalse("byte primitive is not a native JSON type", Primitives.isNativeJsonType(byte.class));
        assertFalse("Short wrapper is not a native JSON type", Primitives.isNativeJsonType(Short.class));
        assertFalse("short primitive is not a native JSON type", Primitives.isNativeJsonType(short.class));
        assertFalse("String[] is not a native JSON type", Primitives.isNativeJsonType(String[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonTypeWithNullThrowsNPE() {
        Primitives.isNativeJsonType(null);
    }

    // ------------------------------------------------------------------------
    // Direct verification of static sets (package‑private, accessible in same package)
    // ------------------------------------------------------------------------

    @Test
    public void testPrimitiveWrappersSetContents() {
        // Expected wrapper classes
        Class<?>[] expected = {
                Byte.class, Integer.class, Long.class, Double.class,
                Character.class, Float.class, Boolean.class, Short.class
        };
        // Verify size
        assertThat("PRIMITIVE_WRAPPERS should contain exactly 8 elements", PRIMITIVE_WRAPPERS, hasSize(8));
        // Verify each expected class is present
        for (Class<?> clazz : expected) {
            assertTrue("PRIMITIVE_WRAPPERS should contain " + clazz.getSimpleName(),
                    PRIMITIVE_WRAPPERS.contains(clazz));
        }
        // Verify a non‑wrapper (e.g., String) is not present
        assertFalse("PRIMITIVE_WRAPPERS should not contain String.class", PRIMITIVE_WRAPPERS.contains(String.class));
    }

    @Test
    public void testNativeJsonTypesSetContents() {
        Class<?>[] expected = {
                Long.class, long.class,
                Double.class, double.class,
                String.class,
                Boolean.class, boolean.class,
                Object[].class
        };
        assertThat("NATIVE_JSON_TYPES should contain exactly 8 elements", NATIVE_JSON_TYPES, hasSize(8));
        for (Class<?> clazz : expected) {
            assertTrue("NATIVE_JSON_TYPES should contain " + clazz.getSimpleName(),
                    NATIVE_JSON_TYPES.contains(clazz));
        }
        // Ensure a type that is not supposed to be native JSON is absent
        assertFalse("NATIVE_JSON_TYPES should not contain Integer.class", NATIVE_JSON_TYPES.contains(Integer.class));
    }
}
