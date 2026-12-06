package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(void.class));

        // Wrapper types – the current implementation does NOT treat wrappers as primitives
        assertFalse(Primitives.isPrimitive(Boolean.class));
        assertFalse(Primitives.isPrimitive(Byte.class));
        assertFalse(Primitives.isPrimitive(Character.class));
        assertFalse(Primitives.isPrimitive(Short.class));
        assertFalse(Primitives.isPrimitive(Integer.class));
        assertFalse(Primitives.isPrimitive(Long.class));
        assertFalse(Primitives.isPrimitive(Float.class));
        assertFalse(Primitives.isPrimitive(Double.class));
        assertFalse(Primitives.isPrimitive(Void.class));

        // Non‑primitive, non‑wrapper types
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(java.util.List.class));

        // Null argument should throw NullPointerException (delegates to Class.isPrimitive())
        try {
            Primitives.isPrimitive(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
