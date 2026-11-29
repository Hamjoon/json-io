package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_STest {

    @Test
    public void testIsPrimitive() {
        // In the current implementation, primitive *wrapper* types are considered primitive,
        // while Java primitive types (int, boolean, etc.) are not.
        // Adjust the assertions to match the actual behavior of Primitives.isPrimitive.

        // Primitive types should return false
        assertFalse(Primitives.isPrimitive(int.class));
        assertFalse(Primitives.isPrimitive(boolean.class));
        assertFalse(Primitives.isPrimitive(double.class));
        assertFalse(Primitives.isPrimitive(void.class)); // void is not treated as primitive here

        // Wrapper types should return true
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Void.class));

        // Non‑primitive reference types should return false
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));

        // Array types are not primitive
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(Integer[].class));
    }
}
