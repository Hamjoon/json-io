package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_SBTest {

    @Test
    public void testIsPrimitive() {
        // primitive types
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(char.class));
        assertTrue(Primitives.isPrimitive(void.class));

        // wrapper types
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Boolean.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Character.class));
        assertTrue(Primitives.isPrimitive(Void.class)); // Void is a wrapper for void

        // non‑primitive, non‑wrapper types
        assertFalse(Primitives.isPrimitive(String.class));
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(java.util.List.class));

        // null argument should throw NullPointerException
        try {
            Primitives.isPrimitive(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException ignored) {
            // expected behavior
        }
    }
}
