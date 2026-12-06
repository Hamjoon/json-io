package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PrimitivesTest {

    // -----------------------------------------------------------------
    // Public method signatures extracted from Primitives
    // -----------------------------------------------------------------
    // public static boolean isPrimitive(Class<?> c)
    // public static boolean isNativeJsonType(Class<?> c)

    // -----------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testIsPrimitive_WithPrimitiveInt_ReturnsTrue() {
        assertTrue(Primitives.isPrimitive(int.class));
    }

    @Test
    public void testIsPrimitive_WithPrimitiveBoolean_ReturnsTrue() {
        assertTrue(Primitives.isPrimitive(boolean.class));
    }

    @Test
    public void testIsPrimitive_WithWrapperInteger_ReturnsTrue() {
        assertTrue(Primitives.isPrimitive(Integer.class));
    }

    @Test
    public void testIsPrimitive_WithWrapperBoolean_ReturnsTrue() {
        assertTrue(Primitives.isPrimitive(Boolean.class));
    }

    @Test
    public void testIsPrimitive_WithNonPrimitiveString_ReturnsFalse() {
        assertFalse(Primitives.isPrimitive(String.class));
    }

    @Test
    public void testIsPrimitive_WithCustomClass_ReturnsFalse() {
        assertFalse(Primitives.isPrimitive(PrimitivesTest.class));
    }

    @Test
    public void testIsNativeJsonType_WithLongWrapper_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(Long.class));
    }

    @Test
    public void testIsNativeJsonType_WithPrimitiveLong_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(long.class));
    }

    @Test
    public void testIsNativeJsonType_WithDoubleWrapper_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(Double.class));
    }

    @Test
    public void testIsNativeJsonType_WithPrimitiveDouble_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(double.class));
    }

    @Test
    public void testIsNativeJsonType_WithString_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(String.class));
    }

    @Test
    public void testIsNativeJsonType_WithBooleanWrapper_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
    }

    @Test
    public void testIsNativeJsonType_WithPrimitiveBoolean_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(boolean.class));
    }

    @Test
    public void testIsNativeJsonType_WithObjectArray_ReturnsTrue() {
        assertTrue(Primitives.isNativeJsonType(Object[].class));
    }

    @Test
    public void testIsNativeJsonType_WithPrimitiveInt_ReturnsFalse() {
        assertFalse(Primitives.isNativeJsonType(int.class));
    }

    @Test
    public void testIsNativeJsonType_WithWrapperInteger_ReturnsFalse() {
        assertFalse(Primitives.isNativeJsonType(Integer.class));
    }

    @Test
    public void testIsNativeJsonType_WithCustomClass_ReturnsFalse() {
        assertFalse(Primitives.isNativeJsonType(PrimitivesTest.class));
    }

    // -----------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testIsPrimitive_NullArgument_ThrowsNPE() {
        Primitives.isPrimitive(null);
    }

    @Test(expected = NullPointerException.class)
    public void testIsNativeJsonType_NullArgument_ThrowsNPE() {
        Primitives.isNativeJsonType(null);
    }

    @Test
    public void testIsPrimitive_AllPrimitiveWrappers_ReturnTrue() {
        Class<?>[] wrappers = {
                Byte.class, Short.class, Integer.class, Long.class,
                Float.class, Double.class, Character.class, Boolean.class
        };
        for (Class<?> w : wrappers) {
            assertTrue("Wrapper " + w.getName() + " should be considered primitive", Primitives.isPrimitive(w));
        }
    }

    @Test
    public void testIsNativeJsonType_AllNativeJsonTypes_ReturnTrue() {
        Class<?>[] nativeTypes = {
                Long.class, long.class,
                Double.class, double.class,
                String.class,
                Boolean.class, boolean.class,
                Object[].class
        };
        for (Class<?> nt : nativeTypes) {
            assertTrue("Native JSON type " + nt.getName() + " should be recognized", Primitives.isNativeJsonType(nt));
        }
    }

    @Test
    public void testIsPrimitive_VariousNonPrimitives_ReturnFalse() {
        Class<?>[] nonPrimitives = {
                String.class,
                Object.class,
                Object[].class,
                java.util.Date.class,
                PrimitivesTest.class
        };
        for (Class<?> np : nonPrimitives) {
            assertFalse("Class " + np.getName() + " should NOT be considered primitive", Primitives.isPrimitive(np));
        }
    }

    @Test
    public void testIsNativeJsonType_VariousNonNativeTypes_ReturnFalse() {
        Class<?>[] nonNative = {
                Integer.class, int.class,
                Float.class, float.class,
                Character.class, char.class,
                java.util.List.class,
                java.util.Map.class,
                PrimitivesTest.class
        };
        for (Class<?> nn : nonNative) {
            assertFalse("Class " + nn.getName() + " should NOT be a native JSON type", Primitives.isNativeJsonType(nn));
        }
    }

    // -----------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers
    // -----------------------------------------------------------------

    @Test
    public void testIsPrimitive_HamcrestMatchers() {
        assertThat(Primitives.isPrimitive(float.class), is(true));
        assertThat(Primitives.isPrimitive(Float.class), is(true));
        assertThat(Primitives.isPrimitive(java.math.BigDecimal.class), is(false));
    }

    @Test
    public void testIsNativeJsonType_HamcrestMatchers() {
        assertThat(Primitives.isNativeJsonType(String.class), is(true));
        assertThat(Primitives.isNativeJsonType(int.class), is(false));
        assertThat(Primitives.isNativeJsonType(java.util.HashMap.class), is(false));
    }
}
