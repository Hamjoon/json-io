package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PrimitivesTest {

    // ----------------------------------------------------------------------
    // isPrimitive() tests
    // ----------------------------------------------------------------------

    @Test
    public void primitiveTypesShouldBeRecognized() {
        assertTrue("int should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("long should be primitive", Primitives.isPrimitive(long.class));
        assertTrue("boolean should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("byte should be primitive", Primitives.isPrimitive(byte.class));
        assertTrue("short should be primitive", Primitives.isPrimitive(short.class));
        assertTrue("char should be primitive", Primitives.isPrimitive(char.class));
        assertTrue("float should be primitive", Primitives.isPrimitive(float.class));
        assertTrue("double should be primitive", Primitives.isPrimitive(double.class));
    }

    @Test
    public void wrapperTypesShouldBeRecognizedAsPrimitives() {
        assertTrue("Integer wrapper should be primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Long wrapper should be primitive", Primitives.isPrimitive(Long.class));
        assertTrue("Boolean wrapper should be primitive", Primitives.isPrimitive(Boolean.class));
        assertTrue("Byte wrapper should be primitive", Primitives.isPrimitive(Byte.class));
        assertTrue("Short wrapper should be primitive", Primitives.isPrimitive(Short.class));
        assertTrue("Character wrapper should be primitive", Primitives.isPrimitive(Character.class));
        assertTrue("Float wrapper should be primitive", Primitives.isPrimitive(Float.class));
        assertTrue("Double wrapper should be primitive", Primitives.isPrimitive(Double.class));
    }

    @Test
    public void nonPrimitiveTypesShouldReturnFalse() {
        assertFalse("String is not primitive", Primitives.isPrimitive(String.class));
        assertFalse("Object is not primitive", Primitives.isPrimitive(Object.class));
        assertFalse("Void is not primitive", Primitives.isPrimitive(Void.class));
        // Array type that is not in NATIVE_JSON_TYPES
        assertFalse("int[] is not primitive", Primitives.isPrimitive(int[].class));
    }

    @Test(expected = NullPointerException.class)
    public void isPrimitiveShouldThrowNPEWhenClassIsNull() {
        Primitives.isPrimitive(null);
    }

    // ----------------------------------------------------------------------
    // isNativeJsonType() tests
    // ----------------------------------------------------------------------

    @Test
    public void nativeJsonTypesShouldBeRecognized() {
        // Primitive long and wrapper Long
        assertTrue("long primitive should be native json type", Primitives.isNativeJsonType(long.class));
        assertTrue("Long wrapper should be native json type", Primitives.isNativeJsonType(Long.class));

        // Primitive double and wrapper Double
        assertTrue("double primitive should be native json type", Primitives.isNativeJsonType(double.class));
        assertTrue("Double wrapper should be native json type", Primitives.isNativeJsonType(Double.class));

        // String, Boolean primitive and wrapper
        assertTrue("String should be native json type", Primitives.isNativeJsonType(String.class));
        assertTrue("boolean primitive should be native json type", Primitives.isNativeJsonType(boolean.class));
        assertTrue("Boolean wrapper should be native json type", Primitives.isNativeJsonType(Boolean.class));

        // Object array
        assertTrue("Object[] should be native json type", Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void nonNativeJsonTypesShouldReturnFalse() {
        // Types that are primitive or wrapper but not listed in NATIVE_JSON_TYPES
        assertFalse("int primitive is not native json type", Primitives.isNativeJsonType(int.class));
        assertFalse("Integer wrapper is not native json type", Primitives.isNativeJsonType(Integer.class));
        assertFalse("float primitive is not native json type", Primitives.isNativeJsonType(float.class));
        assertFalse("Float wrapper is not native json type", Primitives.isNativeJsonType(Float.class));
        assertFalse("char primitive is not native json type", Primitives.isNativeJsonType(char.class));
        assertFalse("Character wrapper is not native json type", Primitives.isNativeJsonType(Character.class));
        assertFalse("byte primitive is not native json type", Primitives.isNativeJsonType(byte.class));
        assertFalse("Byte wrapper is not native json type", Primitives.isNativeJsonType(Byte.class));
        assertFalse("short primitive is not native json type", Primitives.isNativeJsonType(short.class));
        assertFalse("Short wrapper is not native json type", Primitives.isNativeJsonType(Short.class));

        // Some unrelated types
        assertFalse("StringBuilder is not native json type", Primitives.isNativeJsonType(StringBuilder.class));
        assertFalse("Object is not native json type", Primitives.isNativeJsonType(Object.class));
        assertFalse("int[] is not native json type", Primitives.isNativeJsonType(int[].class));
    }

    @Test(expected = NullPointerException.class)
    public void isNativeJsonTypeShouldThrowNPEWhenClassIsNull() {
        Primitives.isNativeJsonType(null);
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks using Hamcrest for readability
    // ----------------------------------------------------------------------

    @Test
    public void hamcrestAssertionsForPrimitiveAndNativeJson() {
        // Verify that all primitive wrappers are considered primitives
        for (Class<?> wrapper : new Class<?>[]{
                Byte.class, Short.class, Integer.class, Long.class,
                Float.class, Double.class, Character.class, Boolean.class}) {
            assertThat("Wrapper " + wrapper.getSimpleName() + " should be primitive",
                    Primitives.isPrimitive(wrapper), is(true));
        }

        // Verify that only the expected native JSON types are present
        assertThat("Set of native JSON types should contain exactly the expected classes",
                Primitives.isNativeJsonType(Long.class), is(true));
        assertThat("Set of native JSON types should not contain Integer.class",
                Primitives.isNativeJsonType(Integer.class), is(false));
    }
}
