package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(void.class));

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

        // Null argument – should throw NullPointerException
        try {
            Primitives.isPrimitive(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
