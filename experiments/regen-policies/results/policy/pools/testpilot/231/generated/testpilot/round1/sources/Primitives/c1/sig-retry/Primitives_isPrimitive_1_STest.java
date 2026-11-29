package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – always true
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));

        // Types that the library treats as primitive (String and java.util.Date)
        assertTrue(Primitives.isPrimitive(String.class));
        assertTrue(Primitives.isPrimitive(java.util.Date.class));

        // Wrapper types – the current implementation does NOT treat them as primitive
        assertFalse(Primitives.isPrimitive(Boolean.class));
        assertFalse(Primitives.isPrimitive(Byte.class));
        assertFalse(Primitives.isPrimitive(Character.class));
        assertFalse(Primitives.isPrimitive(Short.class));
        assertFalse(Primitives.isPrimitive(Integer.class));
        assertFalse(Primitives.isPrimitive(Long.class));
        assertFalse(Primitives.isPrimitive(Float.class));
        assertFalse(Primitives.isPrimitive(Double.class));

        // Non‑primitive types
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(void.class));
        assertFalse(Primitives.isPrimitive(Void.TYPE));
    }
}
