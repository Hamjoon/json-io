package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBTest {

    @Test
    public void testIsPrimitive() {
        // primitive types – the current implementation treats them as NOT primitive
        assertFalse(Primitives.isPrimitive(int.class));
        assertFalse(Primitives.isPrimitive(boolean.class));
        assertFalse(Primitives.isPrimitive(double.class));
        assertFalse(Primitives.isPrimitive(char.class));
        assertFalse(Primitives.isPrimitive(void.class));

        // wrapper types – these are considered primitive by the implementation
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Void.class)); // Void is a wrapper for void

        // non‑primitive, non‑wrapper types
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(java.util.List.class));

        // null argument – the method returns false rather than throwing an exception
        assertFalse(Primitives.isPrimitive(null));
    }
}
