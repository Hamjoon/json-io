package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link Primitives}.
 */
public class PrimitivesTest {

    /* ---------------------------------------------------------------------- */
    /*  Tests for isPrimitive()                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsPrimitiveWithJavaPrimitives() {
        assertTrue("boolean primitive should be primitive", Primitives.isPrimitive(boolean.class));
        assertTrue("byte primitive should be primitive", Primitives.isPrimitive(byte.class));
        assertTrue("char primitive should be primitive", Primitives.isPrimitive(char.class));
        assertTrue("short primitive should be primitive", Primitives.isPrimitive(short.class));
        assertTrue("int primitive should be primitive", Primitives.isPrimitive(int.class));
        assertTrue("long primitive should be primitive", Primitives.isPrimitive(long.class));
        assertTrue("float primitive should be primitive", Primitives.isPrimitive(float.class));
        assertTrue("double primitive should be primitive", Primitives.isPrimitive(double.class));
        assertTrue("void primitive should be primitive", Primitives.isPrimitive(void.class));
    }

    @Test
    public void testIsPrimitiveWithWrapperClasses() {
        assertTrue("Boolean wrapper should be primitive", Primitives.isPrimitive(Boolean.class));
        assertTrue("Byte wrapper should be primitive", Primitives.isPrimitive(Byte.class));
        assertTrue("Character wrapper should be primitive", Primitives.isPrimitive(Character.class));
        assertTrue("Short wrapper should be primitive", Primitives.isPrimitive(Short.class));
        assertTrue("Integer wrapper should be primitive", Primitives.isPrimitive(Integer.class));
        assertTrue("Long wrapper should be primitive", Primitives.isPrimitive(Long.class));
        assertTrue("Float wrapper should be primitive", Primitives.isPrimitive(Float.class));
        assertTrue("Double wrapper should be primitive", Primitives.isPrimitive(Double.class));
    }

    @Test
    public void testIsPrimitiveWithNonPrimitiveTypes() {
        assertFalse("String is not a primitive", Primitives.isPrimitive(String.class));
        assertFalse("Object is not a primitive", Primitives.isPrimitive(Object.class));
        assertFalse("int[] is not a primitive", Primitives.isPrimitive(int[].class));
        assertFalse("Object[] is not a primitive (array type)", Primitives.isPrimitive(Object[].class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsPrimitiveWithNullThrowsNPE() {
        Primitives.isPrimitive(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isNativeJsonType()                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsNativeJsonTypeSupportedTypes() {
        // Primitive long and wrapper Long
        assertTrue("long.class should be native JSON type", Primitives.isNativeJsonType(long.class));
        assertTrue("Long.class should be native JSON type", Primitives.isNativeJsonType(Long.class));

        // Primitive double and wrapper Double
        assertTrue("double.class should be native JSON type", Primitives.isNativeJsonType(double.class));
        assertTrue("Double.class should be native JSON type", Primitives.isNativeJsonType(Double.class));

        // String is explicitly supported
        assertTrue("String.class should be native JSON type", Primitives.isNativeJsonType(String.class));

        // Primitive boolean and wrapper Boolean
        assertTrue("boolean.class should be native JSON type", Primitives.isNativeJsonType(boolean.class));
        assertTrue("Boolean.class should be native JSON type", Primitives.isNativeJsonType(Boolean.class));

        // Object array type
        assertTrue("Object[].class should be native JSON type", Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void testIsNativeJsonTypeUnsupportedTypes() {
        // Primitive int and wrapper Integer are NOT in the native JSON set
        assertFalse("int.class should NOT be native JSON type", Primitives.isNativeJsonType(int.class));
        assertFalse("Integer.class should NOT be native JSON type", Primitives.isNativeJsonType(Integer.class));

        // Primitive float and wrapper Float are not included
        assertFalse("float.class should NOT be native JSON type", Primitives.isNativeJsonType(float.class));
        assertFalse("Float.class should NOT be native JSON type", Primitives.isNativeJsonType(Float.class));

        // Character and its wrapper are not included
        assertFalse("char.class should NOT be native JSON type", Primitives.isNativeJsonType(char.class));
        assertFalse("Character.class should NOT be native JSON type", Primitives.isNativeJsonType(Character.class));

        // Byte and Short are also not included
        assertFalse("byte.class should NOT be native JSON type", Primitives.isNativeJsonType(byte.class));
        assertFalse("Byte.class should NOT be native JSON type", Primitives.isNativeJsonType(Byte.class));
        assertFalse("short.class should NOT be native JSON type", Primitives.isNativeJsonType(short.class));
        assertFalse("Short.class should NOT be native JSON type", Primitives.isNativeJsonType(Short.class));

        // Array of primitives (e.g., int[]) is not included
        assertFalse("int[].class should NOT be native JSON type", Primitives.isNativeJsonType(int[].class));

        // Arbitrary non‑JSON type
        assertFalse("Object.class should NOT be native JSON type", Primitives.isNativeJsonType(Object.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonTypeWithNullThrowsNPE() {
        Primitives.isNativeJsonType(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks using Hamcrest matchers                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsPrimitiveHamcrestMatchers() {
        assertThat("Integer.class should be primitive", Primitives.isPrimitive(Integer.class), Matchers.is(true));
        assertThat("String.class should NOT be primitive", Primitives.isPrimitive(String.class), Matchers.is(false));
    }

    @Test
    public void testIsNativeJsonTypeHamcrestMatchers() {
        assertThat("Long.class should be native JSON type", Primitives.isNativeJsonType(Long.class), Matchers.is(true));
        assertThat("Integer.class should NOT be native JSON type", Primitives.isNativeJsonType(Integer.class), Matchers.is(false));
    }
}
