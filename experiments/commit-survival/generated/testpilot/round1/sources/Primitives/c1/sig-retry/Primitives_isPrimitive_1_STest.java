package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isPrimitive_1_STest {

    @Test
    public void testIsPrimitive() {
        // primitive types – always true
        assertTrue(Primitives.isPrimitive(boolean.class));
        assertTrue(Primitives.isPrimitive(byte.class));
        assertTrue(Primitives.isPrimitive(short.class));
        assertTrue(Primitives.isPrimitive(int.class));
        assertTrue(Primitives.isPrimitive(long.class));
        assertTrue(Primitives.isPrimitive(float.class));
        assertTrue(Primitives.isPrimitive(double.class));
        assertTrue(Primitives.isPrimitive(char.class));

        // wrapper types that json‑io treats as primitives
        // (all Number subclasses and Character are considered primitive)
        assertTrue(Primitives.isPrimitive(Byte.class));
        assertTrue(Primitives.isPrimitive(Short.class));
        assertTrue(Primitives.isPrimitive(Integer.class));
        assertTrue(Primitives.isPrimitive(Long.class));
        assertTrue(Primitives.isPrimitive(Float.class));
        assertTrue(Primitives.isPrimitive(Double.class));
        assertTrue(Primitives.isPrimitive(Character.class));

        // Boolean wrapper is *not* treated as a primitive by the library
        assertFalse(Primitives.isPrimitive(Boolean.class));

        // String is treated as a primitive by the library
        assertTrue(Primitives.isPrimitive(String.class));

        // non‑primitive types
        assertFalse(Primitives.isPrimitive(Object.class));
        assertFalse(Primitives.isPrimitive(void.class));
        assertFalse(Primitives.isPrimitive(int[].class));
        assertFalse(Primitives.isPrimitive(java.util.List.class));
    }
}
