package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – the current implementation treats them as non‑primitive
        assertFalse(Primitives.isPrimitive(boolean.class));
        assertFalse(Primitives.isPrimitive(byte.class));
        assertFalse(Primitives.isPrimitive(char.class));
        assertFalse(Primitives.isPrimitive(short.class));
        assertFalse(Primitives.isPrimitive(int.class));
        assertFalse(Primitives.isPrimitive(long.class));
        assertFalse(Primitives.isPrimitive(float.class));
        assertFalse(Primitives.isPrimitive(double.class));
        assertFalse(Primitives.isPrimitive(void.class));

        // Primitive wrapper types – should be true
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Void.class));

        // Non‑primitive, non‑wrapper types – should be false
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(java.math.BigDecimal.class));

        // Null argument – the method returns false rather than throwing
        assertFalse(Primitives.isPrimitive(null));
    }
}
