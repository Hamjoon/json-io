package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SBDTest {

    // A simple user‑defined class for negative testing
    private static class Dummy {}

    @Test
    public void testIsNativeJsonType() {
        // Positive cases – wrapper types and String are considered native JSON types
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(Byte.class));
        assertTrue(Primitives.isNativeJsonType(Short.class));
        assertTrue(Primitives.isNativeJsonType(Integer.class));
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(Float.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));
        assertTrue(Primitives.isNativeJsonType(String.class));

        // Negative cases – primitive types, Character, and non‑JSON native types
        assertFalse(Primitives.isNativeJsonType(boolean.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(long.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(double.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(Character.class));

        // Types that are not considered native JSON types
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(java.util.Date.class));
        assertFalse(Primitives.isNativeJsonType(java.util.ArrayList.class));
        assertFalse(Primitives.isNativeJsonType(Dummy.class));
    }
}
