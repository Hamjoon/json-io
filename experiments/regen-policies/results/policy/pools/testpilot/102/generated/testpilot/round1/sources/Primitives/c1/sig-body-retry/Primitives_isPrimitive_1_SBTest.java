package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – the library treats only wrapper classes as “primitive”
        assertFalse(Primitives.isPrimitive(int.class));
        assertFalse(Primitives.isPrimitive(boolean.class));
        assertFalse(Primitives.isPrimitive(double.class));
        assertFalse(Primitives.isPrimitive(void.class)); // void.class is not considered primitive by Primitives.isPrimitive()

        // Primitive wrapper types – these are recognised as primitive by the utility
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Void.class));

        // Non‑primitive, non‑wrapper types
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(int[].class));
    }
}
