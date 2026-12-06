package com.cedarsoftware.io;

import com.cedarsoftware.io.Primitives;
import org.junit.Test;
import static org.junit.Assert.*;

public class Primitives_isNativeJsonType_2_SDTest {

    @Test
    public void testIsNativeJsonType() {
        // Primitive types – should be false (the library treats only wrapper types as native JSON types)
        assertFalse(Primitives.isNativeJsonType(boolean.class));
        assertFalse(Primitives.isNativeJsonType(byte.class));
        assertFalse(Primitives.isNativeJsonType(short.class));
        assertFalse(Primitives.isNativeJsonType(int.class));
        assertFalse(Primitives.isNativeJsonType(long.class));
        assertFalse(Primitives.isNativeJsonType(char.class));
        assertFalse(Primitives.isNativeJsonType(float.class));
        assertFalse(Primitives.isNativeJsonType(double.class));

        // Wrapper types – should be true
        assertTrue(Primitives.isNativeJsonType(Boolean.class));
        assertTrue(Primitives.isNativeJsonType(Byte.class));
        assertTrue(Primitives.isNativeJsonType(Short.class));
        assertTrue(Primitives.isNativeJsonType(Integer.class));
        assertTrue(Primitives.isNativeJsonType(Long.class));
        assertTrue(Primitives.isNativeJsonType(Character.class));
        assertTrue(Primitives.isNativeJsonType(Float.class));
        assertTrue(Primitives.isNativeJsonType(Double.class));

        // String is also a native JSON type
        assertTrue(Primitives.isNativeJsonType(String.class));

        // Non‑primitive / non‑wrapper types – should be false
        assertFalse(Primitives.isNativeJsonType(Object.class));
        assertFalse(Primitives.isNativeJsonType(void.class));
        assertFalse(Primitives.isNativeJsonType(Void.class));
        assertFalse(Primitives.isNativeJsonType(int[].class));
    }
}
